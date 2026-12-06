package com.petshop.order.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pet_shipment")
public class Shipment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String company;
    private String trackingNo;
    private Integer status;
    private String traces;
    private LocalDateTime shippedTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
