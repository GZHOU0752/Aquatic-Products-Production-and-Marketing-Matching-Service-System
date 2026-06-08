package com.yxsc.controller;

import com.yxsc.common.Result;
import com.yxsc.entity.PriceTrend;
import com.yxsc.service.PriceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "价格行情接口")
@RestController
@RequestMapping("/api/price")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @Operation(summary = "获取价格趋势数据")
    @GetMapping("/trend")
    public Result<List<PriceTrend>> trend(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String variety,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.ok(priceService.getPriceTrends(category, variety, startDate, endDate));
    }

    @Operation(summary = "获取最新行情")
    @GetMapping("/latest")
    public Result<List<PriceTrend>> latest() {
        return Result.ok(priceService.getLatestPrices());
    }

    @Operation(summary = "获取所有品类")
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        return Result.ok(priceService.getCategories());
    }

    @Operation(summary = "获取品类下的品种")
    @GetMapping("/varieties")
    public Result<List<String>> varieties(@RequestParam String category) {
        return Result.ok(priceService.getVarieties(category));
    }

    @Operation(summary = "获取品类均价统计")
    @GetMapping("/category-avg")
    public Result<List<Map<String, Object>>> categoryAvgPrice() {
        return Result.ok(priceService.getCategoryAvgPrice());
    }
}
