package com.youlu.client.controller;

import com.youlu.client.dto.WxLoginRequest;
import com.youlu.client.dto.UserInfoResponse;
import com.youlu.client.dto.MerchantApplyRequest;
import com.youlu.client.dto.DeliveryApplyRequest;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.domain.model.LoginUser;
import com.youlu.common.payment.entity.enums.CashierEnum;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.framework.web.service.TokenService;
import com.youlu.system.service.ISysUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端接口（微信小程序调用）
 *
 * @author water
 */
@RestController
@RequestMapping("/client")
public class ClientController extends BaseController {

    private static final String CLIENT_TYPE_MP = "MP";
    private static final String VIP_PREFIX = "VIP_";
    private static final String PROMOTER_PREFIX = "PROMOTER_";

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private TokenService tokenService;

    /**
     * 微信小程序登录/注册
     */
    @PostMapping("/login")
    public AjaxResult wxLogin(@RequestBody WxLoginRequest request) {
        SysUser user = sysUserService.wxLogin(request.getCode(), request.getInviteCode(), request.getUserId());
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUser(user);
        String token = tokenService.createToken(loginUser);
        return AjaxResult.success("ok", token);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/user/info")
    public AjaxResult getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserService.selectUserById(userId);
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }

        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        List<String> roleCodes = sysUserService.getUserRoleCodes(userId);
        response.setRoleCodes(roleCodes);
        return AjaxResult.success(response);
    }

    /**
     * 会员充值下单
     * 返回收银台支付参数，由前端继续调用现有支付入口完成微信支付
     */
    @PostMapping("/member/recharge")
    public AjaxResult rechargeVip() {
        Long userId = SecurityUtils.getUserId();
        PayParam payParam = new PayParam();
        payParam.setOrderType(CashierEnum.RECHARGE.name());
        payParam.setClientType(CLIENT_TYPE_MP);
        payParam.setSn(VIP_PREFIX + userId);
        return AjaxResult.success(payParam);
    }

    /**
     * 申请推广员
     * 先校验直推注册人数与申请状态，再返回收银台支付参数
     */
    @PostMapping("/apply/promoter")
    public AjaxResult applyPromoter() {
        Long userId = SecurityUtils.getUserId();
        String paymentNo = PROMOTER_PREFIX + userId;
        sysUserService.applyPromoter(userId, paymentNo);
        PayParam payParam = new PayParam();
        payParam.setOrderType(CashierEnum.RECHARGE.name());
        payParam.setClientType(CLIENT_TYPE_MP);
        payParam.setSn(paymentNo);
        return AjaxResult.success(payParam);
    }

    /**
     * 申请商家
     */
    @PostMapping("/apply/merchant")
    public AjaxResult applyMerchant(@RequestBody MerchantApplyRequest request) {
        Long userId = SecurityUtils.getUserId();
        Long applicationId = sysUserService.applyMerchant(
                userId,
                request.getBusinessLicense(),
                request.getIdCardFront(),
                request.getIdCardBack(),
                request.getStorePhoto(),
                request.getServiceProviderId(),
                request.getPromoterId()
        );
        return AjaxResult.success(applicationId);
    }

    /**
     * 申请配送员
     */
    @PostMapping("/apply/delivery")
    public AjaxResult applyDelivery(@RequestBody DeliveryApplyRequest request) {
        Long userId = SecurityUtils.getUserId();
        Long applicationId = sysUserService.applyDelivery(
                userId,
                request.getIdCardFront(),
                request.getIdCardBack(),
                request.getHealthCert()
        );
        return AjaxResult.success(applicationId);
    }
}
