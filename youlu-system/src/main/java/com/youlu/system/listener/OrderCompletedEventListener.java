package com.youlu.system.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.system.domain.Orders;
import com.youlu.system.event.OrderCompletedEvent;
import com.youlu.system.mapper.OrdersMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.service.IProfitService;
import com.youlu.system.service.IStarPointService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 订单完成事件监听器（M5星火值发放 + M6分润发放）
 * <p>
 * 订单完成后触发：
 * 1. M5: 根据配送方式决定是否给用户发放星火值，同时计算邀请星火值给上级用户
 * 2. M6: 触发三级分销分润和商家绑定业务员分润计算
 * </p>
 *
 * @author water
 */
@Component
public class OrderCompletedEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCompletedEventListener.class);

    private static final String DELIVERY_TYPE_SELF_PICKUP = "self_pickup";
    private static final String DELIVERY_TYPE_MERCHANT = "merchant_delivery";
    private static final String DELIVERY_TYPE_SERVICE_PROVIDER = "service_provider_delivery";
    private static final String DELIVERY_TYPE_DELIVERY_USER = "delivery_user_delivery";
    private static final String MERCHANT_ACCEPT_ACCEPTED = "accepted";
    private static final String MERCHANT_ACCEPT_REJECTED = "rejected";

    @Autowired
    private IStarPointService starPointService;

    @Autowired
    private IProfitService profitService;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 处理订单完成事件：发放星火值 + 邀请星火值 + 分润
     */
    @EventListener
    public void handleOrderCompleted(OrderCompletedEvent event) {
        Orders order = event.getOrder();
        log.info("订单完成事件触发，订单号：{}", order.getOrderNo());

        // M5: 发放星火值
        Orders dbOrder = ordersMapper.selectById(order.getId());
        if (dbOrder != null && !Integer.valueOf(1).equals(dbOrder.getStarPointsDistributed())) {
            try {
                distributeStarPoints(dbOrder);
            } catch (Exception e) {
                log.error("订单{}星火值发放异常: {}", order.getOrderNo(), e.getMessage(), e);
            }
        }

        // M6: 发放分润
        try {
            profitService.calculateAndDistributeProfit(order);
        } catch (Exception e) {
            log.error("订单{}分润发放异常: {}", order.getOrderNo(), e.getMessage(), e);
        }
    }

    private void distributeStarPoints(Orders order) {
        boolean giveUserPoints = shouldGiveUserPoints(order);
        if (giveUserPoints) {
            // 用户获得商品价格等额星火值
            long points = order.getProductAmount().longValue();
            if (points > 0) {
                starPointService.increaseStarPoints(order.getUserId(), points, "order",
                        order.getOrderNo(), "购物获得星火值");
                log.info("用户{}获得{}星火值，订单号{}", order.getUserId(), points, order.getOrderNo());
            }
            // 邀请星火值：被邀请人每完成10元订单，邀请人获得1星火值
            distributeInvitePoints(order);
        } else if (MERCHANT_ACCEPT_REJECTED.equals(order.getMerchantAcceptStatus())) {
            // 商家拒绝配送时，商家获得商品价格等额星火值
            long points = order.getProductAmount().longValue();
            if (points > 0) {
                starPointService.increaseStarPoints(order.getMerchantId(), points, "merchant_reject",
                        order.getOrderNo(), "商家拒绝配送获得星火值");
                log.info("商家{}获得{}星火值（拒绝配送），订单号{}", order.getMerchantId(), points, order.getOrderNo());
            }
        }
        // 标记星火值已发放
        order.setStarPointsDistributed(1);
        order.setUpdateBy("system");
        order.setUpdateTime(new Date());
        ordersMapper.updateById(order);
    }

    /**
     * 判断是否给用户发放星火值
     * - 自取：发放
     * - 商家接单配送：发放
     * - 服务商配送：发放
     * - 配送员抢单配送（商家拒绝后）：不发放
     */
    private boolean shouldGiveUserPoints(Orders order) {
        String deliveryType = order.getDeliveryType();
        if (DELIVERY_TYPE_SELF_PICKUP.equals(deliveryType)) {
            return true;
        }
        if (DELIVERY_TYPE_SERVICE_PROVIDER.equals(deliveryType)) {
            return true;
        }
        if (DELIVERY_TYPE_MERCHANT.equals(deliveryType)) {
            return MERCHANT_ACCEPT_ACCEPTED.equals(order.getMerchantAcceptStatus());
        }
        if (DELIVERY_TYPE_DELIVERY_USER.equals(deliveryType)) {
            return false;
        }
        return false;
    }

    /**
     * 发放邀请星火值：被邀请人每完成10元商品价格订单，邀请人获得1星火值
     */
    private void distributeInvitePoints(Orders order) {
        SysUser user = sysUserMapper.selectUserById(order.getUserId());
        if (user == null || user.getParentId() == null || user.getParentId() <= 0) {
            return;
        }
        long invitePoints = order.getProductAmount().longValue() / 10;
        if (invitePoints > 0) {
            starPointService.increaseStarPoints(user.getParentId(), invitePoints, "invite",
                    order.getOrderNo(), "邀请用户" + order.getUserId() + "下单获得邀请星火值");
            log.info("邀请人{}获得{}邀请星火值，订单号{}", user.getParentId(), invitePoints, order.getOrderNo());
        }
    }
}
