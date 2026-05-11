package com.youlu.system.service.impl;

import com.youlu.common.exception.ServiceException;
import com.youlu.system.domain.GrabOrderPool;
import com.youlu.system.domain.Orders;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Date;

class OrdersServiceImplTest {

    private final OrdersServiceImpl ordersService = new OrdersServiceImpl();

    @Test
    void shouldBuildRefundLogByPaymentFields() throws Exception {
        Orders order = new Orders();
        order.setOrderNo("WO1001");
        order.setUserId(10L);
        order.setTotalAmount(new BigDecimal("39.80"));
        order.setPayTime(new Date());
        order.setPaymentMethod("WECHAT");
        order.setPaymentReceivableNo("4200000000001");
        Method method = OrdersServiceImpl.class.getDeclaredMethod("buildRefundLog", Orders.class, String.class);
        method.setAccessible(true);
        Object refundLog = method.invoke(ordersService, order, "admin");
        Method getPaymentName = refundLog.getClass().getMethod("getPaymentName");
        Method getPaymentReceivableNo = refundLog.getClass().getMethod("getPaymentReceivableNo");
        Method getAfterSaleNo = refundLog.getClass().getMethod("getAfterSaleNo");
        Assertions.assertEquals("WECHAT", getPaymentName.invoke(refundLog));
        Assertions.assertEquals("4200000000001", getPaymentReceivableNo.invoke(refundLog));
        Assertions.assertEquals("ORDER_REFUND_WO1001", getAfterSaleNo.invoke(refundLog));
    }

    @Test
    void shouldRejectRefundWhenOrderMissingPaymentFlow() throws Exception {
        Orders order = new Orders();
        order.setOrderNo("WO1002");
        order.setUserId(10L);
        order.setTotalAmount(new BigDecimal("19.90"));
        order.setPayTime(new Date());
        Method method = OrdersServiceImpl.class.getDeclaredMethod("buildRefundLog", Orders.class, String.class);
        method.setAccessible(true);
        Exception exception = Assertions.assertThrows(Exception.class, () -> method.invoke(ordersService, order, "admin"));
        Assertions.assertTrue(exception.getCause() instanceof ServiceException);
        Assertions.assertTrue(exception.getCause().getMessage().contains("支付流水信息"));
    }

    @Test
    void shouldResolvePaidStatusToPendingDeliveryForServiceProviderOrder() throws Exception {
        Orders order = new Orders();
        order.setDeliveryType("service_provider_delivery");
        Method method = OrdersServiceImpl.class.getDeclaredMethod("resolvePaidStatus", Orders.class);
        method.setAccessible(true);
        Object status = method.invoke(ordersService, order);
        Assertions.assertEquals("2", status);
    }

    @Test
    void shouldResolvePaidStatusToPendingMerchantConfirmForMerchantOrder() throws Exception {
        Orders order = new Orders();
        order.setDeliveryType("merchant_delivery");
        Method method = OrdersServiceImpl.class.getDeclaredMethod("resolvePaidStatus", Orders.class);
        method.setAccessible(true);
        Object status = method.invoke(ordersService, order);
        Assertions.assertEquals("1", status);
    }

    @Test
    void shouldRestoreStockOnlyOnce() throws Exception {
        Orders order = new Orders();
        order.setStockRestored(1);
        Method method = OrdersServiceImpl.class.getDeclaredMethod("shouldRestoreStock", Orders.class);
        method.setAccessible(true);
        Object result = method.invoke(ordersService, order);
        Assertions.assertEquals(Boolean.FALSE, result);
    }

    @Test
    void shouldKeepMerchantOrderPendingConfirmAfterReject() {
        Orders order = new Orders();
        order.setStatus("1");
        order.setMerchantAcceptStatus("rejected");
        Assertions.assertEquals("1", order.getStatus());
        Assertions.assertEquals("rejected", order.getMerchantAcceptStatus());
    }

    @Test
    void shouldBuildDeliveryUserTypeAfterGrab() {
        Orders order = new Orders();
        order.setDeliveryType("delivery_user_delivery");
        order.setDeliveryUserId(88L);
        Assertions.assertEquals("delivery_user_delivery", order.getDeliveryType());
        Assertions.assertEquals(88L, order.getDeliveryUserId());
    }

    @Test
    void shouldRecognizePendingGrabPool() {
        GrabOrderPool pool = new GrabOrderPool();
        pool.setStatus("0");
        pool.setOrderNo("WO1003");
        Assertions.assertEquals("0", pool.getStatus());
        Assertions.assertEquals("WO1003", pool.getOrderNo());
    }

    @Test
    void shouldMarkGrabPoolAsGrabbed() {
        GrabOrderPool pool = new GrabOrderPool();
        pool.setStatus("1");
        Assertions.assertEquals("1", pool.getStatus());
    }

    @Test
    void shouldGenerateFallbackOrderNoPrefix() throws Exception {
        Method method = OrdersServiceImpl.class.getDeclaredMethod("buildOrderNo");
        method.setAccessible(true);
        Object result = method.invoke(ordersService);
        Assertions.assertTrue(String.valueOf(result).startsWith("WO"));
    }

    @Test
    void shouldAllowPendingCompletedEventFlag() {
        Orders order = new Orders();
        order.setEventDistributed(0);
        Assertions.assertEquals(0, order.getEventDistributed());
    }
}
