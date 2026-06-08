package com.yxsc.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yxsc.dto.SupplyDto;
import com.yxsc.entity.Supply;

public interface SupplyService extends IService<Supply> {

    /**
     * 发布供应信息
     */
    Supply publish(Long userId, SupplyDto dto);

    /**
     * 分页查询供应列表
     */
    Page<Supply> pageList(int current, int size, String category, String keyword, Long userId);

    /**
     * 获取供应详情（含浏览次数+1）
     */
    Supply getDetail(Long id);

    /**
     * 更新供应信息
     */
    void updateSupply(Long userId, Long id, SupplyDto dto);

    /**
     * 下架供应
     */
    void offShelf(Long userId, Long id);

    /**
     * 获取热门供应（Redis缓存）
     */
    Page<Supply> getHotSupplies(int size);
}
