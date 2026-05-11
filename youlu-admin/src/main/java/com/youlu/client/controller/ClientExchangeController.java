package com.youlu.client.controller;

import com.youlu.client.dto.ExchangeDTO;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.ExchangeRecords;
import com.youlu.system.service.IExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端星火商城兑换接口
 *
 * @author water
 */
@RestController
@RequestMapping("/client/star-mall")
public class ClientExchangeController extends BaseController {

    @Autowired
    private IExchangeService exchangeService;

    /**
     * 使用星火值兑换商品（生成核销码）
     */
    @PostMapping("/exchange")
    public AjaxResult exchange(@RequestBody ExchangeDTO dto) {
        Long userId = SecurityUtils.getUserId();
        ExchangeRecords record = exchangeService.exchangeProduct(userId, dto.getProductId());
        return AjaxResult.success(record.getExchangeCode());
    }

    /**
     * 查询我的未核销兑换码列表
     */
    @GetMapping("/exchange-codes")
    public AjaxResult myExchangeCodes() {
        Long userId = SecurityUtils.getUserId();
        List<ExchangeRecords> list = exchangeService.listUserUnverifiedCodes(userId);
        return AjaxResult.success(list);
    }
}
