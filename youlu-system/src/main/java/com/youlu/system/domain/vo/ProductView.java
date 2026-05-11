package com.youlu.system.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品统一视图对象
 *
 * @author water
 */
@Data
public class ProductView {

    private Long id;

    private String mallType;

    private Long merchantId;

    private String uploaderRole;

    private Long uploaderId;

    private String name;

    private Long exchangePoints;

    private BigDecimal price;

    private BigDecimal deliveryFee;

    private BigDecimal serviceProviderDeliveryFee;

    private BigDecimal storageFee;

    private Integer stock;

    private String imageUrl;

    private String description;

    private String status;

    private String auditStatus;

    private Date auditTime;

    private String auditBy;

    private String rejectReason;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    private String remark;
}
