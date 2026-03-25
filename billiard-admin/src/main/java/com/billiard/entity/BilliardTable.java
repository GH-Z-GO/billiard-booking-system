package com.billiard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("billiard_table")
public class BilliardTable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String tableNo;
    private String type;
    private Integer status;
    private BigDecimal hourlyRate;
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
