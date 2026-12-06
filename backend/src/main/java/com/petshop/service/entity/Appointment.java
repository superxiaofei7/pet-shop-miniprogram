package com.petshop.service.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pet_appointment")
public class Appointment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String appointmentNo;
    private Long userId;
    private Long serviceId;
    private Long storeId;
    private Long staffId;
    private LocalDate appointDate;
    private String timeSlot;
    private String petName;
    private String petType;
    private String contactName;
    private String contactPhone;
    private BigDecimal amount;
    private Integer status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String serviceName;
    @TableField(exist = false)
    private String serviceImage;
    @TableField(exist = false)
    private String storeName;
    @TableField(exist = false)
    private String staffName;
}
