package com.yxsc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("price_trend")
public class PriceTrend {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 品类: SHRIMP-虾, FISH-鱼, OYSTER-蚝 */
    private String category;

    private String variety;
    private BigDecimal avgPrice;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String market;
    private String source;
    private LocalDate recordDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
