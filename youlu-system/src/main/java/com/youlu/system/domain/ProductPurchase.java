package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 采购商城商品实体 products_purchase
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("products_purchase")
public class ProductPurchase extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String uploaderRole;

    private Long uploaderId;

    private String name;

    private java.math.BigDecimal price;

    private java.math.BigDecimal deliveryFee;

    private java.math.BigDecimal serviceProviderDeliveryFee;

    private java.math.BigDecimal storageFee;

    private Integer stock;

    private String imageUrl;

    private String description;

    private String status;

    private String auditStatus;

    private Date auditTime;

    private String auditBy;

    private String rejectReason;

    private String delFlag;
}
