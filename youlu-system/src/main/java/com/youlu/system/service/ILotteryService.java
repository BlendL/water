package com.youlu.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.system.domain.LotteryLogs;
import com.youlu.system.domain.LotteryProducts;

import java.util.List;

/**
 * 抽奖服务接口
 *
 * @author water
 */
public interface ILotteryService extends IService<LotteryProducts> {

    /**
     * 用户每日抽奖（消耗1星火值，100%中奖）
     *
     * @param userId 用户ID
     * @return 中奖日志记录（含核销码）
     * @throws com.youlu.common.exception.ServiceException 今日已抽奖、星火值不足、奖品库存为0时抛出
     */
    LotteryLogs drawLottery(Long userId);

    /**
     * 检查用户今日是否已抽奖
     *
     * @param userId 用户ID
     * @return true-今日已抽过，false-今日未抽过
     */
    boolean hasDrawToday(Long userId);

    /**
     * 查询用户抽奖记录列表
     *
     * @param userId 用户ID
     * @return 抽奖记录列表
     */
    List<LotteryLogs> listUserLotteryLogs(Long userId);
}
