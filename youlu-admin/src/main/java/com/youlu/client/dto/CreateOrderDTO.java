package com.youlu.client.dto;

import lombok.Data;

import java.util.List;

/**
 * 创建订单请求
 *
 * @author water
 */
@Data
public class CreateOrderDTO {

    private Long merchantId;

    private String deliveryMode;

    private Long addressId;

    private String remark;

    private List<CartItemDTO> items;
}
