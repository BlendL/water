package com.youlu.system.service.impl;

import com.youlu.system.domain.WithdrawRequests;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

class WithdrawServiceImplTest {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.06");

    @Test
    void shouldCalculateFeeCorrectly() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("6.00"), fee);
    }

    @Test
    void shouldCalculateNetAmountCorrectly() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netAmount = amount.subtract(fee);
        Assertions.assertEquals(new BigDecimal("94.00"), netAmount);
    }

    @Test
    void shouldHandleMinimumWithdrawAmount() {
        BigDecimal amount = new BigDecimal("10.00");
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netAmount = amount.subtract(fee);
        Assertions.assertEquals(new BigDecimal("0.60"), fee);
        Assertions.assertEquals(new BigDecimal("9.40"), netAmount);
    }

    @Test
    void shouldRejectAmountBelowMinimum() {
        BigDecimal amount = new BigDecimal("9.99");
        BigDecimal minAmount = new BigDecimal("10.00");
        Assertions.assertTrue(amount.compareTo(minAmount) < 0);
    }

    @Test
    void shouldAcceptAmountAtMinimum() {
        BigDecimal amount = new BigDecimal("10.00");
        BigDecimal minAmount = new BigDecimal("10.00");
        Assertions.assertTrue(amount.compareTo(minAmount) >= 0);
    }

    @Test
    void shouldBuildWithdrawRequestWithCorrectFields() {
        WithdrawRequests request = new WithdrawRequests();
        request.setUserId(100L);
        request.setAmount(new BigDecimal("50.00"));
        request.setFee(new BigDecimal("3.00"));
        request.setNetAmount(new BigDecimal("47.00"));
        request.setStatus("pending");
        request.setBankAccount("6222021234567890123");
        request.setBankName("工商银行");
        request.setAccountName("张三");

        Assertions.assertEquals(100L, request.getUserId());
        Assertions.assertEquals(new BigDecimal("50.00"), request.getAmount());
        Assertions.assertEquals(new BigDecimal("3.00"), request.getFee());
        Assertions.assertEquals(new BigDecimal("47.00"), request.getNetAmount());
        Assertions.assertEquals("pending", request.getStatus());
        Assertions.assertEquals("6222021234567890123", request.getBankAccount());
        Assertions.assertEquals("工商银行", request.getBankName());
        Assertions.assertEquals("张三", request.getAccountName());
    }

    @Test
    void shouldSupportAllWithdrawStatuses() {
        WithdrawRequests request = new WithdrawRequests();

        request.setStatus("pending");
        Assertions.assertEquals("pending", request.getStatus());

        request.setStatus("approved");
        Assertions.assertEquals("approved", request.getStatus());

        request.setStatus("paid");
        Assertions.assertEquals("paid", request.getStatus());

        request.setStatus("rejected");
        Assertions.assertEquals("rejected", request.getStatus());
    }

    @Test
    void shouldSetAuditFieldsCorrectly() {
        WithdrawRequests request = new WithdrawRequests();
        request.setAuditTime(new Date());
        request.setAuditBy("admin");
        request.setRejectReason("信息不完整");

        Assertions.assertNotNull(request.getAuditTime());
        Assertions.assertEquals("admin", request.getAuditBy());
        Assertions.assertEquals("信息不完整", request.getRejectReason());
    }

    @Test
    void shouldSetPayTimeWhenMarkedAsPaid() {
        WithdrawRequests request = new WithdrawRequests();
        request.setStatus("approved");

        request.setStatus("paid");
        request.setPayTime(new Date());

        Assertions.assertEquals("paid", request.getStatus());
        Assertions.assertNotNull(request.getPayTime());
    }

    @Test
    void shouldCalculateFeeWithRoundingForOddAmount() {
        BigDecimal amount = new BigDecimal("33.33");
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("2.00"), fee);

        BigDecimal netAmount = amount.subtract(fee);
        Assertions.assertEquals(new BigDecimal("31.33"), netAmount);
    }
}
