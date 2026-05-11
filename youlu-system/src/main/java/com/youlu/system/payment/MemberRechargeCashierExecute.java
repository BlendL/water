package com.youlu.system.payment;

import com.youlu.common.payment.entity.enums.CashierEnum;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.payment.kit.dto.PaymentSuccessParams;
import com.youlu.common.payment.kit.params.CashierExecute;
import com.youlu.common.payment.kit.params.dto.CashierParam;
import com.youlu.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 充值类业务支付回调处理
 *
 * @author water
 */
@Component
public class MemberRechargeCashierExecute implements CashierExecute {

    private static final String VIP_PREFIX = "VIP_";
    private static final String PROMOTER_PREFIX = "PROMOTER_";

    @Autowired
    private ISysUserService sysUserService;

    @Override
    public CashierParam getPaymentParams(PayParam payParam)
    {
        return null;
    }

    @Override
    public void paymentSuccess(PaymentSuccessParams paymentSuccessParams)
    {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (!CashierEnum.RECHARGE.name().equals(payParam.getOrderType()))
        {
            return;
        }
        String sn = payParam.getSn();
        if (sn.startsWith(VIP_PREFIX))
        {
            sysUserService.handleVipPaymentSuccess(sn);
            return;
        }
        if (sn.startsWith(PROMOTER_PREFIX))
        {
            sysUserService.handlePromoterPaymentSuccess(sn, paymentSuccessParams.getReceivableNo());
        }
    }

    @Override
    public Boolean paymentResult(PayParam payParam)
    {
        if (!CashierEnum.RECHARGE.name().equals(payParam.getOrderType()))
        {
            return false;
        }
        String sn = payParam.getSn();
        if (sn.startsWith(VIP_PREFIX))
        {
            return sysUserService.isVipPaymentSuccess(sn);
        }
        if (sn.startsWith(PROMOTER_PREFIX))
        {
            return sysUserService.isPromoterPaymentSuccess(sn);
        }
        return false;
    }

    @Override
    public CashierEnum cashierEnum()
    {
        return CashierEnum.RECHARGE;
    }
}
