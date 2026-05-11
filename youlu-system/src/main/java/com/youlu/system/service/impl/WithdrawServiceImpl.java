package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.WithdrawRequests;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.mapper.WithdrawRequestsMapper;
import com.youlu.system.service.IWithdrawService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 提现服务实现
 * <p>
 * 提现流程：用户申请（余额冻结/扣减）→ 管理员审核 → 线下打款 → 标记已打款。
 * 拒绝时退还用户余额。手续费6%。
 * </p>
 *
 * @author water
 */
@Service
public class WithdrawServiceImpl extends ServiceImpl<WithdrawRequestsMapper, WithdrawRequests> implements IWithdrawService {

    /** 最低提现金额 */
    private static final BigDecimal MIN_WITHDRAW_AMOUNT = new BigDecimal("10.00");

    /** 手续费比例 6% */
    private static final BigDecimal FEE_RATE = new BigDecimal("0.06");

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private WithdrawRequestsMapper withdrawRequestsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(Long userId, BigDecimal amount, String bankAccount,
                              String bankName, String accountName) {
        if (amount.compareTo(MIN_WITHDRAW_AMOUNT) < 0) {
            throw new ServiceException("提现金额不能低于10元");
        }
        SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if (user.getBalance() == null || user.getBalance().compareTo(amount) < 0) {
            throw new ServiceException("余额不足");
        }
        // 扣减用户余额（SQL层面原子操作，带余额充足校验）
        int rows = sysUserMapper.decreaseBalance(userId, amount);
        if (rows == 0) {
            throw new ServiceException("余额扣减失败，请重试");
        }
        // 计算手续费和实际到账金额
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netAmount = amount.subtract(fee);

        // 创建提现申请
        WithdrawRequests request = new WithdrawRequests();
        request.setUserId(userId);
        request.setAmount(amount);
        request.setFee(fee);
        request.setNetAmount(netAmount);
        request.setStatus("pending");
        request.setBankAccount(bankAccount);
        request.setBankName(bankName);
        request.setAccountName(accountName);
        request.setCreateBy(SecurityUtils.getUsername());
        request.setDelFlag("0");
        withdrawRequestsMapper.insert(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditWithdraw(Long requestId, String status, String rejectReason) {
        WithdrawRequests request = withdrawRequestsMapper.selectById(requestId);
        if (request == null) {
            throw new ServiceException("提现申请不存在");
        }
        if (!"pending".equals(request.getStatus())) {
            throw new ServiceException("该申请已处理，不能重复审核");
        }
        request.setStatus(status);
        request.setAuditTime(new Date());
        request.setAuditBy(SecurityUtils.getUsername());

        if ("rejected".equals(status)) {
            // 拒绝时退还用户余额
            request.setRejectReason(rejectReason);
            sysUserMapper.increaseBalance(request.getUserId(), request.getAmount());
        }
        request.setUpdateBy(SecurityUtils.getUsername());
        request.setUpdateTime(new Date());
        withdrawRequestsMapper.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsPaid(Long requestId) {
        WithdrawRequests request = withdrawRequestsMapper.selectById(requestId);
        if (request == null) {
            throw new ServiceException("提现申请不存在");
        }
        if (!"approved".equals(request.getStatus())) {
            throw new ServiceException("只有已通过的申请才能标记打款");
        }
        request.setStatus("paid");
        request.setPayTime(new Date());
        request.setUpdateBy(SecurityUtils.getUsername());
        request.setUpdateTime(new Date());
        withdrawRequestsMapper.updateById(request);
    }
}
