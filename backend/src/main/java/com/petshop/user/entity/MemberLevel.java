package com.petshop.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("pet_member_level")
public class MemberLevel {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer level;
    private String name;
    private Integer minGrowth;
    private BigDecimal discount;
    private String icon;
    private String benefits;
}
