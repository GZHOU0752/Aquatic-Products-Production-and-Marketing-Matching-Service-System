package com.yxsc.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderDto {

    private Long supplyId;
    private Long demandId;

    @NotNull(message = "交易数量不能为空")
    private BigDecimal quantity;

    @NotNull(message = "成交单价不能为空")
    private BigDecimal unitPrice;

    private String remark;
}
