package com.billiard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("consumption")
public class Consumption {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long tableId;
    private BigDecimal amount;
    private String type;
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    // 关联查询用
    private String userName;
    private String tableNo;
}
