package com.yxsc.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.dto.DemandDto;
import com.yxsc.entity.Demand;
import com.yxsc.entity.User;
import com.yxsc.mapper.DemandMapper;
import com.yxsc.mapper.UserMapper;
import com.yxsc.service.DemandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DemandServiceImpl extends ServiceImpl<DemandMapper, Demand> implements DemandService {

    private final UserMapper userMapper;

    @Override
    public Demand publish(Long userId, DemandDto dto) {
        Demand demand = new Demand();
        demand.setUserId(userId);
        demand.setTitle(dto.getTitle());
        demand.setCategory(dto.getCategory());
        demand.setVariety(dto.getVariety());
        demand.setQuantity(dto.getQuantity());
        demand.setPriceMin(dto.getPriceMin());
        demand.setPriceMax(dto.getPriceMax());
        demand.setUnit(StrUtil.isNotBlank(dto.getUnit()) ? dto.getUnit() : "斤");
        demand.setDescription(dto.getDescription());
        demand.setContactPhone(dto.getContactPhone());
        demand.setStatus(1);
        demand.setViewCount(0);

        baseMapper.insert(demand);
        log.info("需求信息发布成功: id={}, title={}", demand.getId(), demand.getTitle());
        return demand;
    }

    @Override
    public Page<Demand> pageList(int current, int size, String category, String keyword, Long userId) {
        LambdaQueryWrapper<Demand> wrapper = new LambdaQueryWrapper<Demand>()
                .eq(Demand::getStatus, 1)
                .eq(userId != null, Demand::getUserId, userId)
                .orderByDesc(Demand::getCreateTime);

        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Demand::getCategory, category);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Demand::getTitle, keyword)
                    .or().like(Demand::getVariety, keyword)
                    .or().like(Demand::getDescription, keyword));
        }

        return page(new Page<>(current, size), wrapper);
    }

    @Override
    public Demand getDetail(Long id) {
        Demand demand = baseMapper.selectById(id);
        if (demand == null || demand.getStatus() != 1) {
            throw new BusinessException(404, "需求信息不存在或已关闭");
        }

        // 增加浏览次数
        demand.setViewCount(demand.getViewCount() + 1);
        baseMapper.updateById(demand);

        // 填充发布者昵称
        User publisher = userMapper.selectById(demand.getUserId());
        if (publisher != null) demand.setNickname(publisher.getNickname());

        return demand;
    }

    @Override
    public void updateDemand(Long userId, Long id, DemandDto dto) {
        Demand demand = baseMapper.selectById(id);
        if (demand == null) {
            throw new BusinessException(404, "需求信息不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权修改此需求信息");
        }

        demand.setTitle(dto.getTitle());
        demand.setCategory(dto.getCategory());
        demand.setVariety(dto.getVariety());
        demand.setQuantity(dto.getQuantity());
        demand.setPriceMin(dto.getPriceMin());
        demand.setPriceMax(dto.getPriceMax());
        demand.setUnit(dto.getUnit());
        demand.setDescription(dto.getDescription());
        demand.setContactPhone(dto.getContactPhone());

        baseMapper.updateById(demand);
        log.info("需求信息更新成功: id={}", id);
    }

    @Override
    public void close(Long userId, Long id) {
        Demand demand = baseMapper.selectById(id);
        if (demand == null) {
            throw new BusinessException(404, "需求信息不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作此需求信息");
        }

        demand.setStatus(2);
        baseMapper.updateById(demand);
        log.info("需求信息关闭: id={}", id);
    }
}
