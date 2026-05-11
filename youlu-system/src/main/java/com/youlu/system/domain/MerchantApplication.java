package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 商家入驻申请实体 merchant_application
 * <p>
 * 记录商家入驻信息及绑定的业务员关系，
 * 用于采购商城商家绑定业务员分润计算。
 * </p>
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchant_application")
public class MerchantApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 商家用户ID（对应 sys_user.user_id） */
    private Long userId;

    /** 营业执照图片URL */
    private String businessLicense;

    /** 身份证正面照片URL */
    private String idCardFront;

    /** 身份证背面照片URL */
    private String idCardBack;

    /** 门店照片URL */
    private String storePhoto;

    /** 绑定的服务商ID */
    private Long serviceProviderId;

    /** 绑定的业务员ID（推广员/经理/总监） */
    private Long promoterId;

    /** 审核状态: pending, approved, rejected */
    private String status;

    /** 审核时间 */
    private Date auditTime;

    /** 审核人 */
    private String auditBy;

    /** 拒绝原因 */
    private String rejectReason;

    /** 删除标志 */
    private String delFlag;
}
