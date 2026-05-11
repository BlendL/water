package com.youlu.client.dto;

import lombok.Data;

/**
 * 购物车商品项
 *
 * @author water
 */
@Data
public class CartItemDTO {

    private Long productId;

    private String mallType;

    private Integer quantity;
}
