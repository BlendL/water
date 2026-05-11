package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单主表实体 orders
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("orders")
public class Orders extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String orderNo;

    private Long userId;

    private Long merchantId;

    private Long serviceProviderId;

    private Long deliveryUserId;

    private BigDecimal totalAmount;

    private BigDecimal productAmount;

    private BigDecimal deliveryFee;

    private Integer quantity;

    private String deliveryType;

    private String deliveryMode;

    private Long addressId;

    private String status;

    private String merchantAcceptStatus;

    private String paymentMethod;

    private String paymentReceivableNo;

    private Integer stockRestored;

    private Integer eventDistributed;

    private Integer starPointsDistributed;

    private Integer profitDistributed;

    /** 商城类型: platform, member, purchase, team, exchange */
    private String mallType;

    private Date payTime;

    private Date deliveryTime;

    private Date completeTime;

    private Date cancelTime;

    private Date refundTime;

    private String delFlag;
}
