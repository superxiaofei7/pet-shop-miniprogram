package com.petshop.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AppointmentRequest {

    @NotNull(message = "请选择服务项目")
    private Long serviceId;

    @NotNull(message = "请选择门店")
    private Long storeId;

    private Long staffId;

    @NotNull(message = "请选择预约日期")
    private LocalDate appointDate;

    @NotBlank(message = "请选择预约时段")
    private String timeSlot;

    private String petName;
    private String petType;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    private String remark;
}
