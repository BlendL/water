package com.youlu.system.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品视图
 *
 * @author water
 */
@Data
public class OrderItemView {

    private Long productId;

    private String mallType;

    private String productName;

    private BigDecimal productPrice;

    private Integer quantity;

    private BigDecimal totalPrice;
}
