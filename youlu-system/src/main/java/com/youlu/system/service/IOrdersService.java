package com.youlu.system.service;

import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.system.domain.GrabOrderPool;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.vo.CreateOrderParam;
import com.youlu.system.domain.vo.OrderDetailView;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单服务接口
 *
 * @author water
 */
public interface IOrdersService {

    String PAYMENT_PREFIX = "ORDER_";

    PayParam createOrder(Long userId, CreateOrderParam param);

    List<Orders> selectUserOrders(Long userId, String status);

    OrderDetailView selectUserOrderDetail(Long userId, String orderNo);

    void cancelOrder(Long userId, String orderNo);

    void confirmReceive(Long userId, String orderNo);

    List<Orders> selectMerchantOrders(Long merchantId, String status);

    List<Orders> selectServiceProviderOrders(Long serviceProviderId, String status);

    List<GrabOrderPool> selectGrabOrderPoolList();

    List<Orders> selectDeliveryOrders(Long deliveryUserId, String status);

    List<Orders> selectAdminOrders(String orderNo, Long userId, Long merchantId, String status);

    void merchantConfirmOrder(String orderNo, Long merchantId);

    void merchantRejectOrder(String orderNo, Long merchantId, String reason);

    void grabOrder(String orderNo, Long deliveryUserId);

    void deliveryCompleteOrder(String orderNo, Long deliveryUserId);

    void serviceProviderDeliverOrder(String orderNo, Long serviceProviderId);

    void serviceProviderCompleteOrder(String orderNo, Long serviceProviderId);

    void refundOrder(String orderNo, String operator);

    void paySuccess(String paymentNo, String paymentMethod, String receivableNo);

    BigDecimal getPaymentTotal(String orderNo);
}
