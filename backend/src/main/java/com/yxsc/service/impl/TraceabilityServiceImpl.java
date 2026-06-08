package com.yxsc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.dto.TraceabilityDto;
import com.yxsc.entity.Supply;
import com.yxsc.entity.Traceability;
import com.yxsc.mapper.SupplyMapper;
import com.yxsc.mapper.TraceabilityMapper;
import com.yxsc.service.TraceabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraceabilityServiceImpl extends ServiceImpl<TraceabilityMapper, Traceability>
        implements TraceabilityService {

    private final SupplyMapper supplyMapper;

    @Override
    public Traceability saveOrUpdateTraceability(Long userId, TraceabilityDto dto) {
        // 校验供应信息是否存在且属于当前用户
        Supply supply = supplyMapper.selectById(dto.getSupplyId());
        if (supply == null) {
            throw new BusinessException(404, "供应信息不存在");
        }
        if (!supply.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权为此供应信息创建溯源档案");
        }

        // 检查是否已存在
        Traceability traceability = baseMapper.selectOne(
                new LambdaQueryWrapper<Traceability>()
                        .eq(Traceability::getSupplyId, dto.getSupplyId()));

        if (traceability == null) {
            traceability = new Traceability();
            traceability.setSupplyId(dto.getSupplyId());
        }

        traceability.setFarmName(dto.getFarmName());
        traceability.setFarmAddress(dto.getFarmAddress());
        traceability.setFarmerName(dto.getFarmerName());
        traceability.setBreedDate(dto.getBreedDate());
        traceability.setHarvestDate(dto.getHarvestDate());
        traceability.setFeedInfo(dto.getFeedInfo());
        traceability.setWaterQuality(dto.getWaterQuality());
        traceability.setCertification(dto.getCertification());
        traceability.setPhotos(dto.getPhotos());
        traceability.setVideoUrl(dto.getVideoUrl());

        saveOrUpdate(traceability);
        log.info("溯源档案保存成功: supplyId={}", dto.getSupplyId());
        return traceability;
    }

    @Override
    public Traceability getBySupplyId(Long supplyId) {
        Traceability traceability = baseMapper.selectOne(
                new LambdaQueryWrapper<Traceability>()
                        .eq(Traceability::getSupplyId, supplyId));
        if (traceability == null) {
            throw new BusinessException(404, "该供应信息暂无溯源档案");
        }
        return traceability;
    }
}
