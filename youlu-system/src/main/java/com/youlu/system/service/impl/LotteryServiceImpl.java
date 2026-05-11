package com.youlu.system.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.LotteryLogs;
import com.youlu.system.domain.LotteryProducts;
import com.youlu.system.mapper.LotteryLogsMapper;
import com.youlu.system.mapper.LotteryProductsMapper;
import com.youlu.system.service.ILotteryService;
import com.youlu.system.service.IStarPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * 抽奖服务实现
 *
 * @author water
 */
@Service
public class LotteryServiceImpl extends ServiceImpl<LotteryProductsMapper, LotteryProducts> implements ILotteryService {

    /** 抽奖消耗星火值 */
    private static final long LOTTERY_COST = 1L;

    @Autowired
    private LotteryProductsMapper lotteryProductsMapper;

    @Autowired
    private LotteryLogsMapper lotteryLogsMapper;

    @Autowired
    private IStarPointService starPointService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryLogs drawLottery(Long userId) {
        // 检查今日是否已抽奖
        if (hasDrawToday(userId)) {
            throw new ServiceException("今天已经抽过奖了，明天再来吧");
        }
        // 检查星火值余额
        Long starPoints = starPointService.getUserStarPoints(userId);
        if (starPoints < LOTTERY_COST) {
            throw new ServiceException("星火值不足，无法抽奖");
        }
        // 获取所有启用且库存>0的奖品
        LambdaQueryWrapper<LotteryProducts> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryProducts::getStatus, "1")
               .eq(LotteryProducts::getDelFlag, "0")
               .gt(LotteryProducts::getStock, 0);
        List<LotteryProducts> prizeList = lotteryProductsMapper.selectList(wrapper);
        if (prizeList.isEmpty()) {
            throw new ServiceException("奖品已领完，请明天再来");
        }
        // 按概率随机抽取奖品
        LotteryProducts selected = selectPrizeByProbability(prizeList);
        // CAS方式扣减奖品库存
        int rows = lotteryProductsMapper.decreaseStock(selected.getId(), selected.getStock());
        if (rows == 0) {
            throw new ServiceException("奖品库存不足，请重试");
        }
        // 扣减用户星火值
        starPointService.decreaseStarPoints(userId, LOTTERY_COST, "lottery", null, "每日抽奖消耗");
        // 生成核销码
        String exchangeCode = generateVerifyCode();
        // 记录抽奖日志
        LotteryLogs log = new LotteryLogs();
        log.setUserId(userId);
        log.setPrizeId(selected.getId());
        log.setPrizeName(selected.getName());
        log.setExchangeCode(exchangeCode);
        log.setStatus("0");
        log.setDrawDate(getTodayStart());
        log.setCreateBy(getOperator());
        log.setCreateTime(new Date());
        log.setUpdateBy(getOperator());
        log.setUpdateTime(new Date());
        log.setDelFlag("0");
        lotteryLogsMapper.insert(log);
        return log;
    }

    @Override
    public boolean hasDrawToday(Long userId) {
        LambdaQueryWrapper<LotteryLogs> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryLogs::getUserId, userId)
               .ge(LotteryLogs::getDrawDate, getTodayStart())
               .eq(LotteryLogs::getDelFlag, "0");
        return lotteryLogsMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<LotteryLogs> listUserLotteryLogs(Long userId) {
        LambdaQueryWrapper<LotteryLogs> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryLogs::getUserId, userId)
               .eq(LotteryLogs::getDelFlag, "0")
               .orderByDesc(LotteryLogs::getCreateTime);
        return lotteryLogsMapper.selectList(wrapper);
    }

    /**
     * 按概率加权随机选择奖品
     * 使用累积概率法：计算所有奖品概率总和，生成随机数落在某个区间则选中对应奖品
     */
    private LotteryProducts selectPrizeByProbability(List<LotteryProducts> prizeList) {
        BigDecimal total = BigDecimal.ZERO;
        for (LotteryProducts p : prizeList) {
            total = total.add(p.getProbability());
        }
        double random = new Random().nextDouble() * total.doubleValue();
        double cumulative = 0.0;
        for (LotteryProducts p : prizeList) {
            cumulative += p.getProbability().doubleValue();
            if (random <= cumulative) {
                return p;
            }
        }
        return prizeList.get(0);
    }

    private String generateVerifyCode() {
        return IdUtil.fastSimpleUUID().toUpperCase().substring(0, 16);
    }

    private Date getTodayStart() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private String getOperator() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception e) {
            return "system";
        }
    }
}
