package com.petshop.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("ai_cost_stat")
public class AiCostStat {

    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private String scene;
    private Integer calls;
    private Integer promptTokens;
    private Integer completionTokens;
    private BigDecimal cost;
    private LocalDateTime createTime;
}
