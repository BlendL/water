//package com.youlu.common.payment.kit.plugin.wallet;
//
//
//import com.youlu.common.core.domain.ResultMessage;
//import com.youlu.common.exception.ServiceException;
//import com.youlu.common.payment.entity.RefundLog;
//import com.youlu.common.payment.entity.enums.CashierEnum;
//import com.youlu.common.payment.entity.enums.PaymentMethodEnum;
//import com.youlu.common.payment.entity.enums.ResultCode;
//import com.youlu.common.payment.entity.enums.ResultUtil;
//import com.youlu.common.payment.kit.CashierSupport;
//import com.youlu.common.payment.kit.Payment;
//import com.youlu.common.payment.kit.dto.PayParam;
//import com.youlu.common.payment.kit.dto.PaymentSuccessParams;
//import com.youlu.common.payment.kit.params.dto.CashierParam;
//import com.youlu.common.payment.service.PaymentService;
//import com.youlu.common.payment.service.RefundLogService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//
///**
// * WalletPlugin
// *
// * @author Chopper
// * @version v1.0
// * 2021-02-20 10:14
// */
//@Slf4j
//@Component
//public class WalletPlugin implements Payment {
//
//    /**
//     * 支付日志
//     */
//    @Autowired
//    private PaymentService paymentService;
//    /**
//     * 退款日志
//     */
//    @Autowired
//    private RefundLogService refundLogService;
//    /**
//     * 会员余额
//     */
//    @Autowired
//    private MemberWalletService memberWalletService;
//    /**
//     * 收银台
//     */
//    @Autowired
//    private CashierSupport cashierSupport;
//
//    @Autowired
//    private RedissonClient redisson;
//
//    @Override
//    public ResultMessage<Object> h5pay(HttpServletRequest request, HttpServletResponse response, PayParam payParam) {
//        savePaymentLog(payParam);
//        return ResultUtil.success(ResultCode.PAY_SUCCESS);
//    }
//
//    @Override
//    public ResultMessage<Object> jsApiPay(HttpServletRequest request, PayParam payParam) {
//        savePaymentLog(payParam);
//        return ResultUtil.success(ResultCode.PAY_SUCCESS);
//    }
//
//    @Override
//    public ResultMessage<Object> appPay(HttpServletRequest request, PayParam payParam) {
//        savePaymentLog(payParam);
//        return ResultUtil.success(ResultCode.PAY_SUCCESS);
//    }
//
//    @Override
//    public ResultMessage<Object> nativePay(HttpServletRequest request, PayParam payParam) {
//        if (payParam.getOrderType().equals(CashierEnum.RECHARGE.name())) {
//            throw new ServiceException(ResultCode.CAN_NOT_RECHARGE_WALLET);
//        }
//        savePaymentLog(payParam);
//        return ResultUtil.success(ResultCode.PAY_SUCCESS);
//    }
//
//    @Override
//    public ResultMessage<Object> mpPay(HttpServletRequest request, PayParam payParam) {
//
//        savePaymentLog(payParam);
//        return ResultUtil.success(ResultCode.PAY_SUCCESS);
//    }
//
//    /**
//     * 保存支付日志
//     *
//     * @param payParam 支付参数
//     */
//    private void savePaymentLog(PayParam payParam) {
//        //同一个会员如果在不同的客户端使用预存款支付，会存在同时支付，无法保证预存款的正确性，所以对会员加锁
//        RLock lock = redisson.getLock(UserContext.getCurrentUser().getId() + "");
//        lock.lock();
//        try {
//            //获取支付收银参数
//            CashierParam cashierParam = cashierSupport.cashierParam(payParam);
//            this.callBack(payParam, cashierParam);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public void refund(RefundLog refundLog) {
//        try {
//            memberWalletService.increase(new MemberWalletUpdateDTO(refundLog.getTotalAmount(),
//                    refundLog.getMemberId(),
//                    "订单[" + refundLog.getOrderSn() + "]，售后单[" + refundLog.getAfterSaleNo() + "]，退还金额[" + refundLog.getTotalAmount() + "]",
//                    DepositServiceTypeEnum.WALLET_REFUND.name()));
//            refundLog.setIsRefund(true);
//            refundLogService.save(refundLog);
//        } catch (Exception e) {
//            log.error("退款失败", e);
//        }
//    }
//
//    /**
//     * 支付订单
//     *
//     * @param payParam     支付参数
//     * @param cashierParam 收银台参数
//     */
//    public void callBack(PayParam payParam, CashierParam cashierParam) {
//
//        //支付信息
//        try {
//            if (UserContext.getCurrentUser() == null) {
//                throw new ServiceException(ResultCode.USER_NOT_LOGIN);
//            }
//            boolean result = memberWalletService.reduce(new MemberWalletUpdateDTO(
//                            cashierParam.getPrice(),
//                            UserContext.getCurrentUser().getId(),
//                            "订单[" + cashierParam.getOrderSns() + "]支付金额[" + cashierParam.getPrice() + "]",
//                            DepositServiceTypeEnum.WALLET_PAY.name()
//                    )
//            );
//            if (result) {
//                try {
//                    PaymentSuccessParams paymentSuccessParams = new PaymentSuccessParams(
//                            PaymentMethodEnum.WALLET.name(),
//                            "",
//                            cashierParam.getPrice(),
//                            payParam
//                    );
//
//                    paymentService.success(paymentSuccessParams);
//                    log.info("支付回调通知：余额支付：{}", payParam);
//                } catch (ServiceException e) {
//                    //业务异常，则支付手动回滚
//                    memberWalletService.increase(new MemberWalletUpdateDTO(
//                            cashierParam.getPrice(),
//                            UserContext.getCurrentUser().getId(),
//                            "订单[" + cashierParam.getOrderSns() + "]支付异常，余额返还[" + cashierParam.getPrice() + "]",
//                            DepositServiceTypeEnum.WALLET_REFUND.name())
//                    );
//                    throw e;
//                }
//            } else {
//                throw new ServiceException(ResultCode.WALLET_INSUFFICIENT);
//            }
//        } catch (ServiceException e) {
//            throw e;
//        } catch (Exception e) {
//            log.info("余额支付异常", e);
//            throw new ServiceException(ResultCode.WALLET_INSUFFICIENT);
//        }
//
//    }
//
//}
