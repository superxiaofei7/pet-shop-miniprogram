package com.petshop.service.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pet_service")
public class ServiceItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String category;
    private String name;
    private String subtitle;
    private String image;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer duration;
    private String description;
    private Long storeId;
    private Integer sales;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
