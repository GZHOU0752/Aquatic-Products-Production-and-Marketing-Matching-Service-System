package com.yxsc.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.dto.SupplyDto;
import com.yxsc.entity.Supply;
import com.yxsc.entity.User;
import com.yxsc.mapper.SupplyMapper;
import com.yxsc.mapper.UserMapper;
import com.yxsc.service.SupplyService;
import com.yxsc.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplyServiceImpl extends ServiceImpl<SupplyMapper, Supply> implements SupplyService {

    private final RedisUtils redisUtils;
    private final UserMapper userMapper;
    private static final String HOT_SUPPLY_KEY = "supply:hot";
    private static final String SUPPLY_DETAIL_KEY = "supply:detail:";

    @Override
    public Supply publish(Long userId, SupplyDto dto) {
        Supply supply = new Supply();
        supply.setUserId(userId);
        supply.setTitle(dto.getTitle());
        supply.setCategory(dto.getCategory());
        supply.setVariety(dto.getVariety());
        supply.setQuantity(dto.getQuantity());
        supply.setPrice(dto.getPrice());
        supply.setUnit(StrUtil.isNotBlank(dto.getUnit()) ? dto.getUnit() : "斤");
        supply.setDescription(dto.getDescription());
        supply.setImages(dto.getImages());
        supply.setOrigin(dto.getOrigin());
        supply.setContactPhone(dto.getContactPhone());
        supply.setStatus(1); // 直接发布，可改为0需要审核
        supply.setViewCount(0);

        baseMapper.insert(supply);
        log.info("供应信息发布成功: id={}, title={}", supply.getId(), supply.getTitle());

        // 删除热门缓存
        try { redisUtils.delete(HOT_SUPPLY_KEY); } catch (Exception e) { log.warn("Redis删除缓存失败: {}", e.getMessage()); }

        return supply;
    }

    @Override
    public Page<Supply> pageList(int current, int size, String category, String keyword, Long userId) {
        LambdaQueryWrapper<Supply> wrapper = new LambdaQueryWrapper<Supply>()
                .eq(Supply::getStatus, 1)
                .eq(userId != null, Supply::getUserId, userId)
                .orderByDesc(Supply::getCreateTime);

        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Supply::getCategory, category);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Supply::getTitle, keyword)
                    .or().like(Supply::getVariety, keyword)
                    .or().like(Supply::getOrigin, keyword));
        }

        return page(new Page<>(current, size), wrapper);
    }

    @Override
    public Supply getDetail(Long id) {
        Supply supply = baseMapper.selectById(id);
        if (supply == null || supply.getStatus() != 1) {
            throw new BusinessException(404, "供应信息不存在或已下架");
        }

        // 增加浏览次数（Redis防刷）
        String key = SUPPLY_DETAIL_KEY + id;
        try {
            if (!redisUtils.hasKey(key)) {
                redisUtils.set(key, "1", 1, TimeUnit.HOURS);
                baseMapper.updateById(new Supply() {{
                    setId(id);
                    setViewCount(supply.getViewCount() + 1);
                }});
                    supply.setViewCount(supply.getViewCount() + 1);
            }
        } catch (Exception e) {
            log.warn("Redis浏览计数异常: {}", e.getMessage());
            baseMapper.updateById(new Supply() {{
                setId(id);
                setViewCount(supply.getViewCount() + 1);
            }});
            supply.setViewCount(supply.getViewCount() + 1);
        }

        // 填充发布者昵称
        User publisher = userMapper.selectById(supply.getUserId());
        log.info("供应详情 userId={}, publisher={}, nickname={}", supply.getUserId(),
                publisher, publisher != null ? publisher.getNickname() : "null");
        if (publisher != null) supply.setNickname(publisher.getNickname());

        return supply;
    }

    @Override
    public void updateSupply(Long userId, Long id, SupplyDto dto) {
        Supply supply = baseMapper.selectById(id);
        if (supply == null) {
            throw new BusinessException(404, "供应信息不存在");
        }
        if (!supply.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权修改此供应信息");
        }

        supply.setTitle(dto.getTitle());
        supply.setCategory(dto.getCategory());
        supply.setVariety(dto.getVariety());
        supply.setQuantity(dto.getQuantity());
        supply.setPrice(dto.getPrice());
        supply.setUnit(dto.getUnit());
        supply.setDescription(dto.getDescription());
        supply.setImages(dto.getImages());
        supply.setOrigin(dto.getOrigin());
        supply.setContactPhone(dto.getContactPhone());

        baseMapper.updateById(supply);
        log.info("供应信息更新成功: id={}", id);
    }

    @Override
    public void offShelf(Long userId, Long id) {
        Supply supply = baseMapper.selectById(id);
        if (supply == null) {
            throw new BusinessException(404, "供应信息不存在");
        }
        if (!supply.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作此供应信息");
        }

        supply.setStatus(2);
        baseMapper.updateById(supply);
        try { redisUtils.delete(HOT_SUPPLY_KEY); } catch (Exception e) { log.warn("Redis删除失败: {}", e.getMessage()); }
        try { redisUtils.delete(SUPPLY_DETAIL_KEY + id); } catch (Exception e) { log.warn("Redis删除失败: {}", e.getMessage()); }
        log.info("供应信息下架: id={}", id);
    }

    @Override
    public Page<Supply> getHotSupplies(int size) {
        // 尝试从Redis获取
        try {
            @SuppressWarnings("unchecked")
            Page<Supply> cached = redisUtils.get(HOT_SUPPLY_KEY, Page.class);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis读取热门供应缓存失败，回退到数据库查询: {}", e.getMessage());
        }

        // 从数据库查询热门供应（按浏览量排序）
        LambdaQueryWrapper<Supply> wrapper = new LambdaQueryWrapper<Supply>()
                .eq(Supply::getStatus, 1)
                .orderByDesc(Supply::getViewCount);

        Page<Supply> page = page(new Page<>(1, size), wrapper);

        // 缓存5分钟（失败不影响业务）
        try {
            redisUtils.set(HOT_SUPPLY_KEY, page, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis写入热门供应缓存失败: {}", e.getMessage());
        }

        return page;
    }
}
