package com.yxsc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("supply")
public class Supply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String title;

    /** 品类: SHRIMP-虾, FISH-鱼, OYSTER-蚝 */
    private String category;

    private String variety;
    private BigDecimal quantity;
    private BigDecimal price;
    private String unit;
    private String description;
    private String images;
    private String origin;
    private String contactPhone;

    /** 状态: 0-待审核, 1-已发布, 2-已下架 */
    private Integer status;

    private Integer viewCount;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 关联的用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String nickname;
}
