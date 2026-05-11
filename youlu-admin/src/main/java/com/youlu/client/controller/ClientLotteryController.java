package com.youlu.client.controller;

import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.LotteryLogs;
import com.youlu.system.service.ILotteryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端每日抽奖接口
 *
 * @author water
 */
@RestController
@RequestMapping("/client/lottery")
public class ClientLotteryController extends BaseController {

    @Autowired
    private ILotteryService lotteryService;

    /**
     * 每日抽奖（消耗1星火值，100%中奖，每天限1次）
     */
    @PostMapping("/draw")
    public AjaxResult draw() {
        Long userId = SecurityUtils.getUserId();
        LotteryLogs log = lotteryService.drawLottery(userId);
        return AjaxResult.success(log);
    }

    /**
     * 查询我的抽奖记录
     */
    @GetMapping("/records")
    public TableDataInfo records() {
        Long userId = SecurityUtils.getUserId();
        List<LotteryLogs> list = lotteryService.listUserLotteryLogs(userId);
        return getDataTable(list);
    }
}
