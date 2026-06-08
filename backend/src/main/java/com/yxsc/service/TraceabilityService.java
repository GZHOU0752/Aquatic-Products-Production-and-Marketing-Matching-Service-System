package com.yxsc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yxsc.dto.TraceabilityDto;
import com.yxsc.entity.Traceability;

public interface TraceabilityService extends IService<Traceability> {

    /**
     * 创建/更新溯源档案
     */
    Traceability saveOrUpdateTraceability(Long userId, TraceabilityDto dto);

    /**
     * 根据供应ID获取溯源档案
     */
    Traceability getBySupplyId(Long supplyId);
}
