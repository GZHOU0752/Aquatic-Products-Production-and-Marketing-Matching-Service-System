package com.yxsc.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yxsc.common.PageResult;
import com.yxsc.common.Result;
import com.yxsc.dto.SupplyDto;
import com.yxsc.entity.Supply;
import com.yxsc.service.SupplyService;
import com.yxsc.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "供应信息接口")
@RestController
@RequestMapping("/api/supply")
@RequiredArgsConstructor
public class SupplyController {

    private final SupplyService supplyService;
    private final MatchService matchService;

    @Operation(summary = "分页查询供应列表")
    @GetMapping("/list")
    public Result<PageResult<Supply>> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId) {
        Page<Supply> page = supplyService.pageList(current, size, category, keyword, userId);
        return Result.ok(PageResult.of(page.getTotal(), current, size, page.getRecords()));
    }

    @Operation(summary = "获取供应详情")
    @GetMapping("/{id}")
    public Result<Supply> detail(@PathVariable Long id) {
        return Result.ok(supplyService.getDetail(id));
    }

    @Operation(summary = "发布供应信息")
    @PostMapping("/publish")
    public Result<Supply> publish(@Valid @RequestBody SupplyDto dto, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Supply supply = supplyService.publish(userId, dto);
        // 异步智能匹配
        matchService.asyncMatchForSupply(supply.getId());
        return Result.ok("发布成功", supply);
    }

    @Operation(summary = "更新供应信息")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody SupplyDto dto, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        supplyService.updateSupply(userId, id, dto);
        return Result.ok();
    }

    @Operation(summary = "下架供应信息")
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        supplyService.offShelf(userId, id);
        return Result.ok();
    }

    @Operation(summary = "获取热门供应")
    @GetMapping("/hot")
    public Result<PageResult<Supply>> hot(@RequestParam(defaultValue = "6") int size) {
        Page<Supply> page = supplyService.getHotSupplies(size);
        return Result.ok(PageResult.of(page.getTotal(), 1, size, page.getRecords()));
    }
}
