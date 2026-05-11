package com.youlu.common.payment.kit.plugin.bank;


import com.youlu.common.enums.connection.ClientTypeEnum;
import com.youlu.common.payment.entity.RefundLog;
import com.youlu.common.payment.entity.enums.PaymentMethodEnum;
import com.youlu.common.payment.kit.Payment;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.payment.kit.dto.PaymentSuccessParams;
import com.youlu.common.payment.kit.params.dto.CashierParam;
import com.youlu.common.payment.service.PaymentService;
import com.youlu.common.payment.service.RefundLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 线下收款
 *
 * @author Chopper
 * @version v1.0
 * 2021-02-20 10:14
 */
@Slf4j
@Component
public class BankTransferPlugin implements Payment {
    /**
     * 退款日志
     */
    @Autowired
    private RefundLogService refundLogService;
    /**
     * 支付日志
     */
    @Autowired
    private PaymentService paymentService;

    @Override
    public void refund(RefundLog refundLog) {
        try {
            refundLog.setIsRefund(true);
            refundLogService.save(refundLog);
        } catch (Exception e) {
            log.error("线下收款错误",e);
        }
    }

//    /**
//     * 支付订单
//     *
//     * @param order 订单
//     */
//    public void callBack(Order order) {
//
//        //收银参数
//        CashierParam cashierParam = new CashierParam();
//        cashierParam.setPrice(order.getFlowPrice());
//        //支付参数
//        PayParam payParam = new PayParam();
//        payParam.setOrderType("ORDER");
//        payParam.setSn(order.getSn());
//        payParam.setClientType(ClientTypeEnum.PC.name());
//
//        PaymentSuccessParams paymentSuccessParams = new PaymentSuccessParams(
//                PaymentMethodEnum.BANK_TRANSFER.name(),
//                "",
//                order.getFlowPrice(),
//                payParam
//        );
//
//        //记录支付日志
//        paymentService.adminPaySuccess(paymentSuccessParams);
//        log.info("支付回调通知：线上支付：{}", payParam);
//    }

}
