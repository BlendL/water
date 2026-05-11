package com.youlu.system.payment;

import com.youlu.common.payment.entity.enums.CashierEnum;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.payment.kit.dto.PaymentSuccessParams;
import com.youlu.common.payment.kit.params.CashierExecute;
import com.youlu.common.payment.kit.params.dto.CashierParam;
import com.youlu.system.service.IOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 订单支付回调处理
 *
 * @author water
 */
@Component
public class OrderCashierExecute implements CashierExecute {

    @Autowired
    private IOrdersService ordersService;

    @Override
    public CashierParam getPaymentParams(PayParam payParam) {
        return null;
    }

    @Override
    public void paymentSuccess(PaymentSuccessParams paymentSuccessParams) {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (!CashierEnum.ORDER.name().equals(payParam.getOrderType())) {
            return;
        }
        if (!payParam.getSn().startsWith(IOrdersService.PAYMENT_PREFIX)) {
            return;
        }
        ordersService.paySuccess(payParam.getSn(), paymentSuccessParams.getPaymentMethod(), paymentSuccessParams.getReceivableNo());
    }

    @Override
    public Boolean paymentResult(PayParam payParam) {
        return false;
    }

    @Override
    public CashierEnum cashierEnum() {
        return CashierEnum.ORDER;
    }
}
