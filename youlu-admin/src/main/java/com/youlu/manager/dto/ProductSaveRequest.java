package com.youlu.manager.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品新增/编辑请求
 *
 * @author water
 */
@Data
public class ProductSaveRequest {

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
