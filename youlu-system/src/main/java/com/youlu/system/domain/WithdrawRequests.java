package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 提现申请实体 withdraw_requests
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("withdraw_requests")
public class WithdrawRequests extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 申请人用户ID */
    private Long userId;

    /** 申请提现金额（人民币） */
    private BigDecimal amount;

    /** 手续费（amount * 0.06） */
    private BigDecimal fee;

    /** 实际到账金额（amount - fee） */
    private BigDecimal netAmount;

    /** 状态: pending, approved, paid, rejected */
    private String status;

    /** 银行卡号 */
    private String bankAccount;

    /** 开户行 */
    private String bankName;

    /** 持卡人姓名 */
    private String accountName;

    /** 审核时间 */
    private Date auditTime;

    /** 审核人 */
    private String auditBy;

    /** 打款时间 */
    private Date payTime;

    /** 拒绝原因 */
    private String rejectReason;

    /** 删除标志 */
    private String delFlag;
}
