package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 财星优选商品实体 products_platform
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("products_platform")
public class ProductPlatform extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private java.math.BigDecimal price;

    private java.math.BigDecimal deliveryFee;

    private java.math.BigDecimal serviceProviderDeliveryFee;

    private java.math.BigDecimal storageFee;

    private Integer stock;

    private String imageUrl;

    private String description;

    private String status;

    private String delFlag;
}
