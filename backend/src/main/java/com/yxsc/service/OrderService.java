package com.yxsc.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yxsc.dto.OrderDto;
import com.yxsc.entity.Order;

import java.util.Map;

public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Long buyerId, OrderDto dto);

    /**
     * 确认订单（卖家）
     */
    void confirmOrder(Long sellerId, Long orderId);

    /**
     * 完成订单
     */
    void completeOrder(Long userId, Long orderId);

    /**
     * 取消订单
     */
    void cancelOrder(Long userId, Long orderId);

    /**
     * 分页查询我的订单（买家/卖家）
     */
    Page<Order> pageMyOrders(Long userId, int current, int size, Integer status);

    /**
     * 获取订单详情
     */
    Order getDetail(Long orderId);

    /**
     * 获取统计数据
     */
    Map<String, Object> getStats(Long userId);
}
