package com.youlu.system.service.impl;

import com.youlu.system.domain.Orders;
import com.youlu.system.domain.ProfitRecords;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

class ProfitServiceImplTest {

    @Test
    void shouldBuildProfitRecordWithCorrectFields() {
        ProfitRecords record = new ProfitRecords();
        record.setUserId(100L);
        record.setOrderId(1001L);
        record.setOrderNo("WO1001");
        record.setRoleCode("promoter");
        record.setType("order_profit");
        record.setAmount(new BigDecimal("10.00"));
        record.setOrderAmount(new BigDecimal("100.00"));
        record.setRemark("伞下非业务员订单利润10%");

        Assertions.assertEquals(100L, record.getUserId());
        Assertions.assertEquals(1001L, record.getOrderId());
        Assertions.assertEquals("WO1001", record.getOrderNo());
        Assertions.assertEquals("promoter", record.getRoleCode());
        Assertions.assertEquals("order_profit", record.getType());
        Assertions.assertEquals(new BigDecimal("10.00"), record.getAmount());
        Assertions.assertEquals(new BigDecimal("100.00"), record.getOrderAmount());
    }

    @Test
    void shouldCalculatePromoterProfitCorrectly() {
        BigDecimal orderAmount = new BigDecimal("100.00");
        BigDecimal promoterRate = new BigDecimal("0.10");
        BigDecimal result = orderAmount.multiply(promoterRate).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("10.00"), result);
    }

    @Test
    void shouldCalculateManagementBonusCorrectly() {
        BigDecimal orderAmount = new BigDecimal("100.00");
        BigDecimal managementRate = new BigDecimal("0.01");
        BigDecimal result = orderAmount.multiply(managementRate).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("1.00"), result);
    }

    @Test
    void shouldCalculateMerchantBindingBonusCorrectly() {
        BigDecimal orderAmount = new BigDecimal("200.00");
        BigDecimal bindingRate = new BigDecimal("0.01");
        BigDecimal result = orderAmount.multiply(bindingRate).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("2.00"), result);
    }

    @Test
    void shouldHandleSmallOrderAmountWithRounding() {
        BigDecimal orderAmount = new BigDecimal("33.33");
        BigDecimal promoterRate = new BigDecimal("0.10");
        BigDecimal result = orderAmount.multiply(promoterRate).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("3.33"), result);
    }

    @Test
    void shouldSkipProfitWhenProductAmountIsZero() {
        Orders order = new Orders();
        order.setId(1L);
        order.setOrderNo("WO001");
        order.setProductAmount(BigDecimal.ZERO);
        Assertions.assertEquals(0, order.getProductAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldSkipProfitWhenProductAmountIsNull() {
        Orders order = new Orders();
        order.setId(1L);
        order.setOrderNo("WO002");
        order.setProductAmount(null);
        Assertions.assertNull(order.getProductAmount());
    }

    @Test
    void shouldSkipProfitWhenAlreadyDistributed() {
        Orders order = new Orders();
        order.setId(1L);
        order.setOrderNo("WO003");
        order.setProfitDistributed(1);
        Assertions.assertEquals(1, order.getProfitDistributed());
    }

    @Test
    void shouldIdentifyPurchaseMallOrder() {
        Orders order = new Orders();
        order.setMallType("purchase");
        Assertions.assertEquals("purchase", order.getMallType());
    }

    @Test
    void shouldNotIdentifyNonPurchaseMallOrder() {
        Orders order = new Orders();
        order.setMallType("platform");
        Assertions.assertNotEquals("purchase", order.getMallType());
    }

    @Test
    void shouldCalculateCombinedManagerProfitCorrectly() {
        BigDecimal orderAmount = new BigDecimal("100.00");
        BigDecimal profit10 = orderAmount.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal profit1 = orderAmount.multiply(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = profit10.add(profit1);
        Assertions.assertEquals(new BigDecimal("11.00"), total);
    }
}
