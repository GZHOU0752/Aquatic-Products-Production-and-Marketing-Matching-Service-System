package com.yxsc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yxsc.entity.PriceTrend;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PriceTrendMapper extends BaseMapper<PriceTrend> {

    @Select("SELECT DISTINCT category FROM price_trend")
    List<String> selectCategories();

    @Select("SELECT DISTINCT variety FROM price_trend WHERE category = #{category}")
    List<String> selectVarietiesByCategory(String category);
}
