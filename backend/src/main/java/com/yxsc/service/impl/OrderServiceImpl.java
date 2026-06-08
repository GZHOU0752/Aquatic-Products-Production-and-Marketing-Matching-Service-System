package com.yxsc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.dto.OrderDto;
import com.yxsc.entity.*;
import com.yxsc.mapper.*;
import com.yxsc.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final SupplyMapper supplyMapper;
    private final DemandMapper demandMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public Order createOrder(Long buyerId, OrderDto dto) {
        // 确定供应信息
        Supply supply = null;
        Demand demand = null;

        if (dto.getSupplyId() != null) {
            supply = supplyMapper.selectById(dto.getSupplyId());
            if (supply == null || supply.getStatus() != 1) {
                throw new BusinessException("供应信息不存在或已下架");
            }
        }

        if (dto.getDemandId() != null) {
            demand = demandMapper.selectById(dto.getDemandId());
            if (demand == null || demand.getStatus() != 1) {
                throw new BusinessException("需求信息不存在或已关闭");
            }
        }

        if (supply == null && demand == null) {
            throw new BusinessException("供应或需求信息不能都为空");
        }

        Order order = new Order();
        order.setOrderNo("YX" + DateUtil.format(DateUtil.date(), "yyyyMMdd") + IdUtil.fastSimpleUUID().substring(0, 8).toUpperCase());
        order.setBuyerId(buyerId);
        order.setSupplyId(dto.getSupplyId());
        order.setDemandId(dto.getDemandId());

        if (supply != null) {
            order.setSellerId(supply.getUserId());
            order.setCategory(supply.getCategory());
            order.setVariety(supply.getVariety());
        } else if (demand != null) {
            order.setSellerId(demand.getUserId());
            order.setCategory(demand.getCategory());
            order.setVariety(demand.getVariety());
        }

        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(dto.getUnitPrice());
        order.setTotalPrice(dto.getUnitPrice().multiply(dto.getQuantity()));
        order.setStatus(0);
        order.setRemark(dto.getRemark());

        baseMapper.insert(order);
        log.info("订单创建成功: orderNo={}", order.getOrderNo());
        return order;
    }

    @Override
    public void confirmOrder(Long sellerId, Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getSellerId().equals(sellerId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态不允许确认");
        }

        order.setStatus(1);
        baseMapper.updateById(order);
        log.info("订单已确认: orderNo={}", order.getOrderNo());
    }

    @Override
    public void completeOrder(Long userId, Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不允许完成");
        }

        order.setStatus(2);
        baseMapper.updateById(order);
        log.info("订单已完成: orderNo={}", order.getOrderNo());
    }

    @Override
    public void cancelOrder(Long userId, Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        if (order.getStatus() == 2) {
            throw new BusinessException("已完成订单无法取消");
        }

        order.setStatus(3);
        baseMapper.updateById(order);
        log.info("订单已取消: orderNo={}", order.getOrderNo());
    }

    @Override
    public Page<Order> pageMyOrders(Long userId, int current, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId))
                .orderByDesc(Order::getCreateTime);

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        Page<Order> page = page(new Page<>(current, size), wrapper);

        // 填充用户名
        for (Order order : page.getRecords()) {
            User buyer = userMapper.selectById(order.getBuyerId());
            User seller = userMapper.selectById(order.getSellerId());
            if (buyer != null) order.setBuyerName(buyer.getNickname());
            if (seller != null) order.setSellerName(seller.getNickname());
        }

        return page;
    }

    @Override
    public Order getDetail(Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        User buyer = userMapper.selectById(order.getBuyerId());
        User seller = userMapper.selectById(order.getSellerId());
        if (buyer != null) order.setBuyerName(buyer.getNickname());
        if (seller != null) order.setSellerName(seller.getNickname());

        return order;
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 总订单数
        Long totalOrders = baseMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId)));
        stats.put("totalOrders", totalOrders);

        // 待确认订单
        Long pendingOrders = baseMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 0)
                        .and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId)));
        stats.put("pendingOrders", pendingOrders);

        // 已完成订单
        Long completedOrders = baseMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 2)
                        .and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId)));
        stats.put("completedOrders", completedOrders);

        // 计算交易总额
        BigDecimal totalAmount = BigDecimal.ZERO;
        var completedList = baseMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 2)
                        .and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId)));
        for (Order order : completedList) {
            totalAmount = totalAmount.add(order.getTotalPrice());
        }
        stats.put("totalAmount", totalAmount);

        return stats;
    }
}
