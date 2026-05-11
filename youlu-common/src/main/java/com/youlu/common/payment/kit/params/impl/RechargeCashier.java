package com.youlu.common.payment.kit.params.impl;

import cn.hutool.json.JSONUtil;

import com.youlu.common.exception.ServiceException;
import com.youlu.common.payment.entity.enums.CashierEnum;
import com.youlu.common.payment.entity.enums.ResultCode;
import com.youlu.common.payment.entity.enums.SettingEnum;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.payment.kit.dto.PaymentSuccessParams;
import com.youlu.common.payment.kit.params.CashierExecute;
import com.youlu.common.payment.kit.params.dto.CashierParam;
import com.youlu.common.payment.service.SettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 充值信息获取
 *
 * @author Chopper
 * @since 2021-01-25 20:00
 */
@Slf4j
@Component
public class RechargeCashier implements CashierExecute {
    private static final String VIP_PREFIX = "VIP_";
    private static final String PROMOTER_PREFIX = "PROMOTER_";

//    /**
//     * 余额
//     */
//    @Autowired
//    private RechargeService rechargeService;
    /**
     * 设置
     */
    @Autowired
    private SettingService settingService;


    @Override
    public CashierEnum cashierEnum() {
        return CashierEnum.RECHARGE;
    }

    @Override
    public void paymentSuccess(PaymentSuccessParams paymentSuccessParams) {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (payParam.getOrderType().equals(CashierEnum.RECHARGE.name())) {
            if (payParam.getSn().startsWith(VIP_PREFIX) || payParam.getSn().startsWith(PROMOTER_PREFIX)) {
                return;
            }
//            rechargeService.paySuccess(payParam.getSn(), paymentSuccessParams.getReceivableNo(),paymentSuccessParams.getPaymentMethod());
            log.info("会员充值-订单号{},第三方流水：{}", payParam.getSn(), paymentSuccessParams.getReceivableNo());
        }
    }


    @Override
    public CashierParam getPaymentParams(PayParam payParam) {
        if (payParam.getOrderType().equals(CashierEnum.RECHARGE.name())) {
            CashierParam cashierParam = new CashierParam();
            cashierParam.setCreateTime(new java.util.Date());
            if (payParam.getSn().startsWith(VIP_PREFIX)) {
                cashierParam.setPrice(19.9D);
                cashierParam.setTitle("会员充值");
                cashierParam.setDetail("会员年费充值");
                cashierParam.setOrderSns(payParam.getSn());
                return cashierParam;
            }
            if (payParam.getSn().startsWith(PROMOTER_PREFIX)) {
                cashierParam.setPrice(399D);
                cashierParam.setTitle("推广员申请");
                cashierParam.setDetail("推广员资格申请支付");
                cashierParam.setOrderSns(payParam.getSn());
                return cashierParam;
            }
            //准备返回的数据
//            //订单信息获取
//            Recharge recharge = rechargeService.getRecharge(payParam.getSn());
//
//            //如果订单已支付，则不能发器支付
//            if (recharge.getPayStatus().equals(PayStatusEnum.PAID.name())) {
//                throw new ServiceException(ResultCode.PAY_DOUBLE_ERROR);
//            }
//
//
//            cashierParam.setPrice(recharge.getRechargeMoney());
//
//            try {
//                BaseSetting baseSetting = JSONUtil.toBean(settingService.get(SettingEnum.BASE_SETTING.name()).getSettingValue(), BaseSetting.class);
//                cashierParam.setTitle(baseSetting.getSiteName());
//            } catch (Exception e) {
//                cashierParam.setTitle("多用户商城，在线充值");
//            }
            cashierParam.setDetail("余额充值");
//            cashierParam.setCreateTime(recharge.getCreateTime());
            return cashierParam;
        }

        return null;
    }

    @Override
    public Boolean paymentResult(PayParam payParam) {
        if (payParam.getOrderType().equals(CashierEnum.RECHARGE.name())) {
            if (payParam.getSn().startsWith(VIP_PREFIX) || payParam.getSn().startsWith(PROMOTER_PREFIX)) {
                return false;
            }
//            Recharge recharge = rechargeService.getRecharge(payParam.getSn());
//            if (recharge != null) {
//                return recharge.getPayStatus().equals(PayStatusEnum.PAID.name());
//            } else {
//                throw new ServiceException(ResultCode.PAY_NOT_EXIST_ORDER);
//            }
        }
        return false;
    }
}
