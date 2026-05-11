package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 推广员申请实体 promoter_application
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("promoter_application")
public class PromoterApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 申请人ID */
    private Long userId;

    /** 申请时邀请人数 */
    private Integer inviteCount;

    /** 支付金额 */
    private BigDecimal paymentAmount;

    /** 支付订单号 */
    private String paymentNo;

    /** 状态: pending_payment, pending_audit, approved, rejected */
    private String status;

    /** 审核时间 */
    private Date auditTime;

    /** 审核人 */
    private String auditBy;

    /** 拒绝原因 */
    private String rejectReason;
}
