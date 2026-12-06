package com.petshop.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSaveRequest {

    @NotNull(message = "请选择分类")
    private Long categoryId;
    /** 手动填写的品牌名称；为空时兼容使用已有 brandId。 */
    @Size(max = 50, message = "品牌名称不能超过 50 个字符")
    private String brandName;
    private Long brandId;
    /** 平台管理员可绑定门店；-1 表示平台商品，未传时编辑操作保留原归属。 */
    private Long storeId;

    @NotBlank(message = "商品名称不能为空")
    private String name;

    private String subtitle;
    private String mainImage;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private BigDecimal memberPrice;
    private Integer stock;
    private Integer status;
    private String detail;
    private String aiSummary;
    private String tags;
    private Integer sortOrder;
}
