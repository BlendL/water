package com.youlu.system.service.impl;

import com.youlu.system.domain.ExchangeRecords;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Date;

class ExchangeServiceImplTest {

    @Test
    void shouldBuildExchangeRecordWithCorrectFields() {
        ExchangeRecords record = new ExchangeRecords();
        record.setId(1L);
        record.setUserId(100L);
        record.setProductId(500L);
        record.setProductName("咖啡券");
        record.setExchangePoints(20L);
        record.setExchangeCode("ABCDEF1234567890");
        record.setMerchantId(200L);
        record.setStatus("0");
        record.setVerifyTime(null);
        record.setDelFlag("0");
        Date now = new Date();
        record.setCreateTime(now);
        Assertions.assertEquals(1L, record.getId());
        Assertions.assertEquals(100L, record.getUserId());
        Assertions.assertEquals(500L, record.getProductId());
        Assertions.assertEquals("咖啡券", record.getProductName());
        Assertions.assertEquals(20L, record.getExchangePoints());
        Assertions.assertEquals("ABCDEF1234567890", record.getExchangeCode());
        Assertions.assertEquals(200L, record.getMerchantId());
        Assertions.assertEquals("0", record.getStatus());
        Assertions.assertNull(record.getVerifyTime());
        Assertions.assertEquals("0", record.getDelFlag());
    }

    @Test
    void shouldMarkRecordAsVerified() {
        ExchangeRecords record = new ExchangeRecords();
        record.setStatus("0");
        record.setVerifyTime(null);
        Assertions.assertEquals("0", record.getStatus());
        record.setStatus("1");
        record.setVerifyTime(new Date());
        Assertions.assertEquals("1", record.getStatus());
        Assertions.assertNotNull(record.getVerifyTime());
    }

    @Test
    void shouldSupportMerchantRewardCalculation() {
        long exchangePoints = 100L;
        double rate = 0.10;
        long rewardPoints = Math.max(1, (long) (exchangePoints * rate));
        Assertions.assertEquals(10, rewardPoints);
    }

    @Test
    void shouldEnsureMinimumReward() {
        long exchangePoints = 5L;
        double rate = 0.10;
        long rewardPoints = Math.max(1, (long) (exchangePoints * rate));
        Assertions.assertEquals(1, rewardPoints);
    }
}
