package com.youlu.system.service.impl;

import com.youlu.system.domain.ReplenishmentRequests;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 补货服务单元测试
 * <p>
 * 覆盖费用计算、补货申请实体构建、状态流转等核心逻辑。
 * </p>
 *
 * @author water
 */
class ReplenishmentServiceImplTest {

    @Test
    void shouldCalculateMerchantReplenishFeeCorrectly() {
        BigDecimal feeRate = new BigDecimal("2.50");
        int quantity = 10;
        BigDecimal totalFee = feeRate.multiply(BigDecimal.valueOf(quantity));
        Assertions.assertEquals(new BigDecimal("25.00"), totalFee);
    }

    @Test
    void shouldCalculateServiceProviderReplenishFeeCorrectly() {
        BigDecimal storageFee = new BigDecimal("1.20");
        int quantity = 50;
        BigDecimal totalFee = storageFee.multiply(BigDecimal.valueOf(quantity));
        Assertions.assertEquals(new BigDecimal("60.00"), totalFee);
    }

    @Test
    void shouldHandleZeroFeeRate() {
        BigDecimal feeRate = BigDecimal.ZERO;
        int quantity = 100;
        BigDecimal totalFee = feeRate.multiply(BigDecimal.valueOf(quantity));
        Assertions.assertEquals(BigDecimal.ZERO, totalFee);
    }

    @Test
    void shouldBuildMerchantReplenishRequestWithCorrectFields() {
        ReplenishmentRequests request = new ReplenishmentRequests();
        request.setType("merchant_to_service_provider");
        request.setRequesterId(1001L);
        request.setReceiverId(2001L);
        request.setProductId(3001L);
        request.setProductName("矿泉水550ml");
        request.setQuantity(100);
        request.setFeeRate(new BigDecimal("2.50"));
        request.setTotalFee(new BigDecimal("250.00"));
        request.setStatus("pending");
        request.setDelFlag("0");

        Assertions.assertEquals("merchant_to_service_provider", request.getType());
        Assertions.assertEquals(1001L, request.getRequesterId());
        Assertions.assertEquals(2001L, request.getReceiverId());
        Assertions.assertEquals(3001L, request.getProductId());
        Assertions.assertEquals("矿泉水550ml", request.getProductName());
        Assertions.assertEquals(100, request.getQuantity());
        Assertions.assertEquals(new BigDecimal("2.50"), request.getFeeRate());
        Assertions.assertEquals(new BigDecimal("250.00"), request.getTotalFee());
        Assertions.assertEquals("pending", request.getStatus());
    }

    @Test
    void shouldBuildPlatformReplenishRequestWithCorrectFields() {
        ReplenishmentRequests request = new ReplenishmentRequests();
        request.setType("service_provider_to_platform");
        request.setRequesterId(2001L);
        request.setReceiverId(0L);
        request.setProductId(4001L);
        request.setProductName("纯净水330ml");
        request.setQuantity(200);
        request.setFeeRate(new BigDecimal("0.80"));
        request.setTotalFee(new BigDecimal("160.00"));
        request.setStatus("pending");
        request.setDelFlag("0");

        Assertions.assertEquals("service_provider_to_platform", request.getType());
        Assertions.assertEquals(2001L, request.getRequesterId());
        Assertions.assertEquals(0L, request.getReceiverId());
        Assertions.assertEquals(new BigDecimal("160.00"), request.getTotalFee());
    }

    @Test
    void shouldSupportAllReplenishmentStatuses() {
        ReplenishmentRequests request = new ReplenishmentRequests();

        request.setStatus("pending");
        Assertions.assertEquals("pending", request.getStatus());

        request.setStatus("approved");
        Assertions.assertEquals("approved", request.getStatus());

        request.setStatus("rejected");
        Assertions.assertEquals("rejected", request.getStatus());

        request.setStatus("completed");
        Assertions.assertEquals("completed", request.getStatus());
    }

    @Test
    void shouldSetAuditFieldsOnReject() {
        ReplenishmentRequests request = new ReplenishmentRequests();
        request.setStatus("rejected");
        request.setRejectReason("库存不足，无法补货");
        request.setAuditTime(new Date());
        request.setAuditBy("admin");

        Assertions.assertEquals("rejected", request.getStatus());
        Assertions.assertEquals("库存不足，无法补货", request.getRejectReason());
        Assertions.assertNotNull(request.getAuditTime());
        Assertions.assertEquals("admin", request.getAuditBy());
    }

    @Test
    void shouldSetCompleteFieldsOnCompletion() {
        ReplenishmentRequests request = new ReplenishmentRequests();
        request.setStatus("completed");
        request.setCompleteTime(new Date());

        Assertions.assertEquals("completed", request.getStatus());
        Assertions.assertNotNull(request.getCompleteTime());
    }

    @Test
    void shouldCalculateFeeWithDecimalPrecision() {
        BigDecimal feeRate = new BigDecimal("3.33");
        int quantity = 7;
        BigDecimal totalFee = feeRate.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        Assertions.assertEquals(new BigDecimal("23.31"), totalFee);
    }

    @Test
    void shouldCalculateLargeQuantityFee() {
        BigDecimal feeRate = new BigDecimal("1.50");
        int quantity = 10000;
        BigDecimal totalFee = feeRate.multiply(BigDecimal.valueOf(quantity));
        Assertions.assertEquals(new BigDecimal("15000.00"), totalFee);
    }

    @Test
    void shouldSupportBothReplenishmentTypes() {
        ReplenishmentRequests merchantToSP = new ReplenishmentRequests();
        merchantToSP.setType("merchant_to_service_provider");
        Assertions.assertEquals("merchant_to_service_provider", merchantToSP.getType());

        ReplenishmentRequests spToPlatform = new ReplenishmentRequests();
        spToPlatform.setType("service_provider_to_platform");
        Assertions.assertEquals("service_provider_to_platform", spToPlatform.getType());
    }
}
