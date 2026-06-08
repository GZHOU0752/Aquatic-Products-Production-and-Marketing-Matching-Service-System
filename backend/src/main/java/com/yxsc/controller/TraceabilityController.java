package com.yxsc.controller;

import com.yxsc.common.Result;
import com.yxsc.dto.TraceabilityDto;
import com.yxsc.entity.Traceability;
import com.yxsc.service.TraceabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "产地溯源接口")
@RestController
@RequestMapping("/api/traceability")
@RequiredArgsConstructor
public class TraceabilityController {

    private final TraceabilityService traceabilityService;

    @Operation(summary = "根据供应ID获取溯源档案")
    @GetMapping("/supply/{supplyId}")
    public Result<Traceability> getBySupplyId(@PathVariable Long supplyId) {
        return Result.ok(traceabilityService.getBySupplyId(supplyId));
    }

    @Operation(summary = "创建/更新溯源档案")
    @PostMapping("/save")
    public Result<Traceability> save(@Valid @RequestBody TraceabilityDto dto, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.ok("保存成功", traceabilityService.saveOrUpdateTraceability(userId, dto));
    }
}
