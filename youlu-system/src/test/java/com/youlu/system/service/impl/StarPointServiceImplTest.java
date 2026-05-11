package com.youlu.system.service.impl;

import com.youlu.common.exception.ServiceException;
import com.youlu.system.domain.StarPointRecord;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StarPointServiceImplTest {

    private final StarPointServiceImpl starPointService = new StarPointServiceImpl();

    @Test
    void shouldRejectIncreaseWithZeroAmount() {
        ServiceException ex = Assertions.assertThrows(ServiceException.class,
                () -> starPointService.increaseStarPoints(1L, 0L, "order", "ORD001", "test"));
        Assertions.assertTrue(ex.getMessage().contains("必须为正数"));
    }

    @Test
    void shouldRejectIncreaseWithNegativeAmount() {
        ServiceException ex = Assertions.assertThrows(ServiceException.class,
                () -> starPointService.increaseStarPoints(1L, -5L, "order", "ORD001", "test"));
        Assertions.assertTrue(ex.getMessage().contains("必须为正数"));
    }

    @Test
    void shouldRejectIncreaseWithNullAmount() {
        ServiceException ex = Assertions.assertThrows(ServiceException.class,
                () -> starPointService.increaseStarPoints(1L, null, "order", "ORD001", "test"));
        Assertions.assertTrue(ex.getMessage().contains("必须为正数"));
    }

    @Test
    void shouldRejectDecreaseWithZeroAmount() {
        ServiceException ex = Assertions.assertThrows(ServiceException.class,
                () -> starPointService.decreaseStarPoints(1L, 0L, "exchange", "EXP001", "test"));
        Assertions.assertTrue(ex.getMessage().contains("必须为正数"));
    }

    @Test
    void shouldRejectDecreaseWithNegativeAmount() {
        ServiceException ex = Assertions.assertThrows(ServiceException.class,
                () -> starPointService.decreaseStarPoints(1L, -3L, "exchange", "EXP001", "test"));
        Assertions.assertTrue(ex.getMessage().contains("必须为正数"));
    }

    @Test
    void shouldRejectTransferToSelf() {
        ServiceException ex = Assertions.assertThrows(ServiceException.class,
                () -> starPointService.transferStarPoints(1L, 1L, 10L));
        Assertions.assertTrue(ex.getMessage().contains("不能转赠给自己"));
    }

    @Test
    void shouldBuildStarPointRecordWithCorrectFields() {
        StarPointRecord record = new StarPointRecord();
        record.setUserId(100L);
        record.setAmount(50L);
        record.setType("order");
        record.setRelatedId("WO123456");
        record.setRemark("购物获得");
        Assertions.assertEquals(100L, record.getUserId());
        Assertions.assertEquals(50L, record.getAmount());
        Assertions.assertEquals("order", record.getType());
        Assertions.assertEquals("WO123456", record.getRelatedId());
        Assertions.assertEquals("购物获得", record.getRemark());
    }

    @Test
    void shouldSupportNegativeAmountInRecord() {
        StarPointRecord record = new StarPointRecord();
        record.setAmount(-10L);
        record.setType("exchange");
        Assertions.assertEquals(-10L, record.getAmount());
    }
}
