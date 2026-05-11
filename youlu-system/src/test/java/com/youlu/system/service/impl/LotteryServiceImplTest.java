package com.youlu.system.service.impl;

import com.youlu.system.domain.LotteryProducts;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class LotteryServiceImplTest {

    private LotteryServiceImpl lotteryService;

    @BeforeEach
    void setUp() {
        lotteryService = new LotteryServiceImpl();
    }

    @Test
    void shouldSelectPrizeByProbability_singlePrize() throws Exception {
        List<LotteryProducts> list = new ArrayList<>();
        LotteryProducts p = new LotteryProducts();
        p.setId(1L);
        p.setName("一等奖");
        p.setProbability(new BigDecimal("100"));
        p.setStock(10);
        list.add(p);
        Method method = LotteryServiceImpl.class.getDeclaredMethod("selectPrizeByProbability", List.class);
        method.setAccessible(true);
        LotteryProducts result = (LotteryProducts) method.invoke(lotteryService, list);
        Assertions.assertEquals(1L, result.getId());
        Assertions.assertEquals("一等奖", result.getName());
    }

    @Test
    void shouldSelectPrizeByProbability_multiplePrizes() throws Exception {
        List<LotteryProducts> list = new ArrayList<>();
        LotteryProducts p1 = new LotteryProducts();
        p1.setId(1L);
        p1.setName("一等奖");
        p1.setProbability(new BigDecimal("5.0000"));
        p1.setStock(5);
        list.add(p1);
        LotteryProducts p2 = new LotteryProducts();
        p2.setId(2L);
        p2.setName("二等奖");
        p2.setProbability(new BigDecimal("15.0000"));
        p2.setStock(10);
        list.add(p2);
        LotteryProducts p3 = new LotteryProducts();
        p3.setId(3L);
        p3.setName("三等奖");
        p3.setProbability(new BigDecimal("80.0000"));
        p3.setStock(20);
        list.add(p3);
        Method method = LotteryServiceImpl.class.getDeclaredMethod("selectPrizeByProbability", List.class);
        method.setAccessible(true);
        LotteryProducts result = (LotteryProducts) method.invoke(lotteryService, list);
        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.getId());
        List<Long> validIds = Arrays.asList(1L, 2L, 3L);
        Assertions.assertTrue(validIds.contains(result.getId()));
    }

    @Test
    void shouldReturnFirstPrizeOnZeroRandom() throws Exception {
        List<LotteryProducts> list = new ArrayList<>();
        LotteryProducts p1 = new LotteryProducts();
        p1.setId(1L);
        p1.setName("奖品A");
        p1.setProbability(new BigDecimal("0"));
        list.add(p1);
        LotteryProducts p2 = new LotteryProducts();
        p2.setId(2L);
        p2.setName("奖品B");
        p2.setProbability(new BigDecimal("100"));
        list.add(p2);
        Method method = LotteryServiceImpl.class.getDeclaredMethod("selectPrizeByProbability", List.class);
        method.setAccessible(true);
        LotteryProducts result = (LotteryProducts) method.invoke(lotteryService, list);
        Assertions.assertEquals(2L, result.getId());
    }

    @Test
    void shouldFallbackToFirstPrize() throws Exception {
        List<LotteryProducts> list = new ArrayList<>();
        LotteryProducts p1 = new LotteryProducts();
        p1.setId(1L);
        p1.setName("唯一奖品");
        p1.setProbability(new BigDecimal("0"));
        list.add(p1);
        Method method = LotteryServiceImpl.class.getDeclaredMethod("selectPrizeByProbability", List.class);
        method.setAccessible(true);
        LotteryProducts result = (LotteryProducts) method.invoke(lotteryService, list);
        Assertions.assertEquals(1L, result.getId());
    }
}
