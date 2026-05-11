package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 商家核销请求DTO
 *
 * @author water
 */
@Data
public class MerchantVerifyDTO {

    /** 核销码 */
    @NotBlank(message = "核销码不能为空")
    private String code;

    /** 核销类型: exchange / lottery */
    @NotBlank(message = "核销类型不能为空")
    private String type;
}
