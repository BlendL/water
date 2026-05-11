package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 星火商城商品实体 products_exchange
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("products_exchange")
public class ProductExchange extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 所属商家/服务商ID（0表示平台） */
    private Long merchantId;

    private String name;

    private Long exchangePoints;

    private Integer stock;

    private String imageUrl;

    private String description;

    /** 服务商配送费（商家补货时按此单价计费） */
    private BigDecimal serviceProviderDeliveryFee;

    /** 仓储费（服务商向平台补货时按此单价计费） */
    private BigDecimal storageFee;

    private String status;

    private String auditStatus;

    private Date auditTime;

    private String auditBy;

    private String rejectReason;

    private String delFlag;
}
