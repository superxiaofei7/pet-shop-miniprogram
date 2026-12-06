package com.petshop.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShipRequest {

    @NotBlank(message = "请选择快递公司")
    private String company;

    @NotBlank(message = "请填写快递单号")
    private String trackingNo;
}
