package com.yxsc.service;

import com.yxsc.entity.PriceTrend;
import java.util.List;
import java.util.Map;

public interface PriceService {

    /**
     * 获取价格走势数据（按品类+品种+日期范围）
     */
    List<PriceTrend> getPriceTrends(String category, String variety, String startDate, String endDate);

    /**
     * 获取最新价格行情
     */
    List<PriceTrend> getLatestPrices();

    /**
     * 获取所有品类列表
     */
    List<String> getCategories();

    /**
     * 获取某品类下的品种列表
     */
    List<String> getVarieties(String category);

    /**
     * 获取品类均价统计
     */
    List<Map<String, Object>> getCategoryAvgPrice();
}
