package com.yxsc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yxsc.common.PageResult;
import com.yxsc.common.Result;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.entity.*;
import com.yxsc.mapper.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "管理员接口")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final SupplyMapper supplyMapper;
    private final DemandMapper demandMapper;
    private final OrderMapper orderMapper;
    private final PasswordEncoder passwordEncoder;

    // ==================== 用户管理 ====================

    @Operation(summary = "用户列表")
    @GetMapping("/users")
    public Result<PageResult<User>> userList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .ne(User::getRole, "ADMIN")
                .eq(role != null, User::getRole, role)
                .orderByDesc(User::getCreateTime);

        Page<User> page = userMapper.selectPage(new Page<>(current, size), wrapper);
        // 隐藏密码
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(PageResult.of(page.getTotal(), current, size, page.getRecords()));
    }

    @Operation(summary = "冻结/解冻用户")
    @PutMapping("/users/{id}/status")
    public Result<Void> toggleUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.ok();
    }

    @Operation(summary = "重置密码")
    @PutMapping("/users/{id}/reset-pwd")
    public Result<Void> resetPassword(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
        return Result.ok();
    }

    // ==================== 内容审核 ====================

    @Operation(summary = "待审核供应列表")
    @GetMapping("/supply/pending")
    public Result<PageResult<Supply>> pendingSupply(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        LambdaQueryWrapper<Supply> wrapper = new LambdaQueryWrapper<Supply>()
                .eq(Supply::getStatus, 0)
                .orderByDesc(Supply::getCreateTime);

        Page<Supply> page = supplyMapper.selectPage(new Page<>(current, size), wrapper);
        return Result.ok(PageResult.of(page.getTotal(), current, size, page.getRecords()));
    }

    @Operation(summary = "审核通过供应")
    @PutMapping("/supply/{id}/approve")
    public Result<Void> approveSupply(@PathVariable Long id) {
        Supply supply = supplyMapper.selectById(id);
        if (supply == null) {
            throw new BusinessException(404, "供应信息不存在");
        }
        supply.setStatus(1);
        supplyMapper.updateById(supply);
        return Result.ok();
    }

    @Operation(summary = "审核驳回供应")
    @PutMapping("/supply/{id}/reject")
    public Result<Void> rejectSupply(@PathVariable Long id) {
        Supply supply = supplyMapper.selectById(id);
        if (supply == null) {
            throw new BusinessException(404, "供应信息不存在");
        }
        supply.setStatus(2);
        supplyMapper.updateById(supply);
        return Result.ok();
    }

    // ==================== 数据统计 ====================

    @Operation(summary = "获取仪表盘统计")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();

        // 用户数
        data.put("totalUsers", userMapper.selectCount(null));
        data.put("farmerCount",
                userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "FARMER")));
        data.put("buyerCount",
                userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "BUYER")));

        // 供应数
        data.put("totalSupplies",
                supplyMapper.selectCount(new LambdaQueryWrapper<Supply>().eq(Supply::getStatus, 1)));
        data.put("pendingSupplies",
                supplyMapper.selectCount(new LambdaQueryWrapper<Supply>().eq(Supply::getStatus, 0)));

        // 需求数
        data.put("totalDemands",
                demandMapper.selectCount(new LambdaQueryWrapper<Demand>().eq(Demand::getStatus, 1)));

        // 订单数
        data.put("totalOrders", orderMapper.selectCount(null));
        data.put("completedOrders",
                orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 2)));
        data.put("pendingOrders",
                orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0)));

        // 今日新增
        String today = LocalDate.now().toString();
        data.put("todaySupplies",
                supplyMapper.selectCount(new LambdaQueryWrapper<Supply>()
                        .ge(Supply::getCreateTime, today + " 00:00:00")));
        data.put("todayOrders",
                orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, today + " 00:00:00")));

        return Result.ok(data);
    }
}
