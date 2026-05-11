package com.youlu.client.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 客户端商品保存请求
 *
 * @author water
 */
@Data
public class ClientProductSaveRequest {

    private String name;

    private Long exchangePoints;

    private BigDecimal price;

    private BigDecimal deliveryFee;

    private BigDecimal serviceProviderDeliveryFee;

    private BigDecimal storageFee;

    private Integer stock;

    private String imageUrl;

    private String description;

    private String remark;
}
