package com.yxsc.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yxsc.dto.DemandDto;
import com.yxsc.entity.Demand;

public interface DemandService extends IService<Demand> {

    /**
     * 发布需求信息
     */
    Demand publish(Long userId, DemandDto dto);

    /**
     * 分页查询需求列表
     */
    Page<Demand> pageList(int current, int size, String category, String keyword, Long userId);

    /**
     * 获取需求详情
     */
    Demand getDetail(Long id);

    /**
     * 更新需求
     */
    void updateDemand(Long userId, Long id, DemandDto dto);

    /**
     * 关闭需求
     */
    void close(Long userId, Long id);
}
