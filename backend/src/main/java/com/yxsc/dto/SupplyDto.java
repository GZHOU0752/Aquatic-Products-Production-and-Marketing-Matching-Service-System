package com.yxsc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class SupplyDto {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "品类不能为空")
    private String category;

    @NotBlank(message = "品种不能为空")
    private String variety;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    @NotNull(message = "单价不能为空")
    private BigDecimal price;

    private String unit;
    private String description;
    private String images;
    private String origin;
    private String contactPhone;
}
