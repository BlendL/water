package com.youlu.system.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品保存参数对象
 *
 * @author water
 */
@Data
public class ProductSaveParam {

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
