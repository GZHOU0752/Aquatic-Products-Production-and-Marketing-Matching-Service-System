package com.yxsc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TraceabilityDto {

    @NotNull(message = "供应ID不能为空")
    private Long supplyId;

    @NotBlank(message = "养殖场名称不能为空")
    private String farmName;

    @NotBlank(message = "养殖场地址不能为空")
    private String farmAddress;

    @NotBlank(message = "养殖户姓名不能为空")
    private String farmerName;

    private LocalDate breedDate;
    private LocalDate harvestDate;
    private String feedInfo;
    private String waterQuality;
    private String certification;
    private String photos;
    private String videoUrl;
}
