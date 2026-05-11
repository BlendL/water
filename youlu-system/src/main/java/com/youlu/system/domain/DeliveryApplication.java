package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 配送员申请实体 delivery_application
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("delivery_application")
public class DeliveryApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 申请人ID */
    private Long userId;

    /** 身份证正面 */
    private String idCardFront;

    /** 身份证背面 */
    private String idCardBack;

    /** 健康证图片 */
    private String healthCert;

    /** 状态: pending, approved, rejected */
    private String status;

    /** 审核时间 */
    private Date auditTime;

    /** 审核人 */
    private String auditBy;

    /** 拒绝原因 */
    private String rejectReason;
}
