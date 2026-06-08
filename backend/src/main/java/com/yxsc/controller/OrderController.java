package com.yxsc.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yxsc.common.PageResult;
import com.yxsc.common.Result;
import com.yxsc.dto.OrderDto;
import com.yxsc.entity.Order;
import com.yxsc.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "订单管理接口")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<Order> create(@Valid @RequestBody OrderDto dto, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.ok("下单成功", orderService.createOrder(userId, dto));
    }

    @Operation(summary = "确认订单（卖家）")
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        orderService.confirmOrder(userId, id);
        return Result.ok();
    }

    @Operation(summary = "完成订单")
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        orderService.completeOrder(userId, id);
        return Result.ok();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        orderService.cancelOrder(userId, id);
        return Result.ok();
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.ok(orderService.getDetail(id));
    }

    @Operation(summary = "分页查询我的订单")
    @GetMapping("/my")
    public Result<PageResult<Order>> myOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Page<Order> page = orderService.pageMyOrders(userId, current, size, status);
        return Result.ok(PageResult.of(page.getTotal(), current, size, page.getRecords()));
    }

    @Operation(summary = "获取订单统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.ok(orderService.getStats(userId));
    }
}
