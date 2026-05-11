package com.youlu.system.domain.vo;

import lombok.Data;

/**
 * 订单商品参数
 *
 * @author water
 */
@Data
public class OrderItemParam {

    private Long productId;

    private String mallType;

    private Integer quantity;
}
