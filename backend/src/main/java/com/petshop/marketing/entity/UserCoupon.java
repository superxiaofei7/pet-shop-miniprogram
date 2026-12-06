package com.petshop.marketing.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pet_user_coupon")
public class UserCoupon {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long templateId;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime receiveTime;
    private LocalDateTime useTime;
    private LocalDateTime expireTime;

    @TableField(exist = false)
    private String name;
    @TableField(exist = false)
    private Integer type;
    @TableField(exist = false)
    private BigDecimal threshold;
    @TableField(exist = false)
    private BigDecimal discount;
    @TableField(exist = false)
    private String description;
}
