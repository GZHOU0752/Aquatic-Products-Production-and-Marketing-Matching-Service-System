package com.yxsc.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yxsc.common.PageResult;
import com.yxsc.common.Result;
import com.yxsc.dto.DemandDto;
import com.yxsc.entity.Demand;
import com.yxsc.service.DemandService;
import com.yxsc.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "需求信息接口")
@RestController
@RequestMapping("/api/demand")
@RequiredArgsConstructor
public class DemandController {

    private final DemandService demandService;
    private final MatchService matchService;

    @Operation(summary = "分页查询需求列表")
    @GetMapping("/list")
    public Result<PageResult<Demand>> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId) {
        Page<Demand> page = demandService.pageList(current, size, category, keyword, userId);
        return Result.ok(PageResult.of(page.getTotal(), current, size, page.getRecords()));
    }

    @Operation(summary = "获取需求详情")
    @GetMapping("/{id}")
    public Result<Demand> detail(@PathVariable Long id) {
        return Result.ok(demandService.getDetail(id));
    }

    @Operation(summary = "发布需求信息")
    @PostMapping("/publish")
    public Result<Demand> publish(@Valid @RequestBody DemandDto dto, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        Demand demand = demandService.publish(userId, dto);
        // 异步智能匹配
        matchService.asyncMatchForDemand(demand.getId());
        return Result.ok("发布成功", demand);
    }

    @Operation(summary = "更新需求信息")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DemandDto dto, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        demandService.updateDemand(userId, id, dto);
        return Result.ok();
    }

    @Operation(summary = "关闭需求")
    @PutMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        demandService.close(userId, id);
        return Result.ok();
    }
}
