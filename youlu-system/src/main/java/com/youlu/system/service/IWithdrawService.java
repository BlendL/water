package com.youlu.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.system.domain.WithdrawRequests;

import java.math.BigDecimal;

/**
 * 提现服务接口
 *
 * @author water
 */
public interface IWithdrawService extends IService<WithdrawRequests> {

    /**
     * 用户发起提现申请
     * <p>
     * 最低10元，6%手续费，余额不足时抛出异常。
     * </p>
     *
     * @param userId      申请人用户ID
     * @param amount      申请金额
     * @param bankAccount 银行卡号
     * @param bankName    开户行
     * @param accountName 持卡人姓名
     */
    void applyWithdraw(Long userId, BigDecimal amount, String bankAccount, String bankName, String accountName);

    /**
     * 管理员审核提现申请
     *
     * @param requestId    提现申请ID
     * @param status       审核状态: approved / rejected
     * @param rejectReason 拒绝原因（status=rejected时必填）
     */
    void auditWithdraw(Long requestId, String status, String rejectReason);

    /**
     * 标记已打款（线下转账完成后调用）
     *
     * @param requestId 提现申请ID
     */
    void markAsPaid(Long requestId);
}
