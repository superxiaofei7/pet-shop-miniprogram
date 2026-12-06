package com.petshop.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewRequest {

    private Long productId;

    @Min(value = 1, message = "评分最低为 1")
    @Max(value = 5, message = "评分最高为 5")
    private Integer rating = 5;

    @NotBlank(message = "评价内容不能为空")
    private String content;

    private String images;
    private Integer anonymous = 0;
}
