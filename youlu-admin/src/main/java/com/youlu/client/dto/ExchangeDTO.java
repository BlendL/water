package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 星火商城兑换请求DTO
 *
 * @author water
 */
@Data
public class ExchangeDTO {

    /** 星火商城商品ID */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
}
