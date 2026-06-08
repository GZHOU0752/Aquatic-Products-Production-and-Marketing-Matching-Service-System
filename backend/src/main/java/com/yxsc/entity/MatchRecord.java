package com.yxsc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("match_record")
public class MatchRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long supplyId;
    private Long demandId;

    /** 匹配度评分(0-100) */
    private BigDecimal matchScore;

    private String matchDetail;

    /** 状态: 0-待查看, 1-已查看, 2-已联系 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 关联的供应标题（非数据库字段） */
    @TableField(exist = false)
    private String supplyTitle;

    /** 关联的需求标题（非数据库字段） */
    @TableField(exist = false)
    private String demandTitle;
}
