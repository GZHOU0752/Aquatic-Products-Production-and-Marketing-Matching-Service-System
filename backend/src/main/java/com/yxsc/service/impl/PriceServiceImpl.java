package com.yxsc.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yxsc.entity.PriceTrend;
import com.yxsc.mapper.PriceTrendMapper;
import com.yxsc.service.PriceService;
import com.yxsc.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PriceServiceImpl implements PriceService {

    private final PriceTrendMapper priceTrendMapper;
    private final RedisUtils redisUtils;

    private static final String PRICE_TREND_KEY = "price:trend:";
    private static final String LATEST_PRICE_KEY = "price:latest";
    private static final String CATEGORY_AVG_KEY = "price:category:avg";

    @Override
    public List<PriceTrend> getPriceTrends(String category, String variety, String startDate, String endDate) {
        String cacheKey = PRICE_TREND_KEY + category + ":" + variety + ":" + startDate + ":" + endDate;

        try {
            @SuppressWarnings("unchecked")
            List<PriceTrend> cached = redisUtils.get(cacheKey, List.class);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis读取价格趋势缓存失败: {}", e.getMessage());
        }

        LambdaQueryWrapper<PriceTrend> wrapper = new LambdaQueryWrapper<PriceTrend>()
                .eq(StrUtil.isNotBlank(category), PriceTrend::getCategory, category)
                .eq(StrUtil.isNotBlank(variety), PriceTrend::getVariety, variety)
                .ge(StrUtil.isNotBlank(startDate), PriceTrend::getRecordDate, startDate)
                .le(StrUtil.isNotBlank(endDate), PriceTrend::getRecordDate, endDate)
                .orderByAsc(PriceTrend::getRecordDate);

        List<PriceTrend> list = priceTrendMapper.selectList(wrapper);

        try {
            redisUtils.set(cacheKey, list, 1, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis写入价格趋势缓存失败: {}", e.getMessage());
        }

        return list;
    }

    @Override
    public List<PriceTrend> getLatestPrices() {
        try {
            @SuppressWarnings("unchecked")
            List<PriceTrend> cached = redisUtils.get(LATEST_PRICE_KEY, List.class);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis读取最新行情缓存失败: {}", e.getMessage());
        }

        // 获取最新日期的数据
        List<PriceTrend> list = priceTrendMapper.selectList(
                new LambdaQueryWrapper<PriceTrend>()
                        .orderByDesc(PriceTrend::getRecordDate)
                        .last("LIMIT 20"));

        try {
            redisUtils.set(LATEST_PRICE_KEY, list, 30, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis写入最新行情缓存失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<String> getCategories() {
        return priceTrendMapper.selectCategories();
    }

    @Override
    public List<String> getVarieties(String category) {
        return priceTrendMapper.selectVarietiesByCategory(category);
    }

    @Override
    public List<Map<String, Object>> getCategoryAvgPrice() {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cached = redisUtils.get(CATEGORY_AVG_KEY, List.class);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis读取品类均价缓存失败: {}", e.getMessage());
        }

        // 获取所有价格数据并按品类分组统计
        List<PriceTrend> allPrices = priceTrendMapper.selectList(
                new LambdaQueryWrapper<PriceTrend>()
                        .orderByDesc(PriceTrend::getRecordDate)
                        .last("LIMIT 100"));

        Map<String, List<PriceTrend>> grouped = allPrices.stream()
                .collect(Collectors.groupingBy(PriceTrend::getCategory));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<PriceTrend>> entry : grouped.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", entry.getKey());
            item.put("categoryName", getCategoryName(entry.getKey()));

            double avg = entry.getValue().stream()
                    .mapToDouble(p -> p.getAvgPrice().doubleValue())
                    .average().orElse(0);
            item.put("avgPrice", Math.round(avg * 100.0) / 100.0);

            double min = entry.getValue().stream()
                    .mapToDouble(p -> p.getMinPrice().doubleValue())
                    .min().orElse(0);
            item.put("minPrice", min);

            double max = entry.getValue().stream()
                    .mapToDouble(p -> p.getMaxPrice().doubleValue())
                    .max().orElse(0);
            item.put("maxPrice", max);

            result.add(item);
        }

        try {
            redisUtils.set(CATEGORY_AVG_KEY, result, 1, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis写入品类均价缓存失败: {}", e.getMessage());
        }
        return result;
    }

    private String getCategoryName(String category) {
        return switch (category) {
            case "SHRIMP" -> "虾类";
            case "FISH" -> "鱼类";
            case "OYSTER" -> "蚝类";
            default -> category;
        };
    }
}
