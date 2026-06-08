package com.yxsc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("traceability")
public class Traceability {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long supplyId;
    private String farmName;
    private String farmAddress;
    private String farmerName;
    private LocalDate breedDate;
    private LocalDate harvestDate;
    private String feedInfo;
    private String waterQuality;
    private String certification;
    private String photos;
    private String videoUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
