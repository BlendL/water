package com.youlu.manager.controller;

import com.youlu.client.dto.MerchantVerifyDTO;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.service.IExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商家端核销接口（兑换码/抽奖码核销）
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/merchant")
public class ManagerMerchantVerifyController extends BaseController {

    @Autowired
    private IExchangeService exchangeService;

    /**
     * 核销兑换码或抽奖码
     *
     * @param dto 核销请求（包含核销码和类型）
     * @return 操作结果
     */
    @Log(title = "商家核销", businessType = BusinessType.UPDATE)
    @PostMapping("/verify")
    public AjaxResult verify(@RequestBody MerchantVerifyDTO dto) {
        Long merchantId = SecurityUtils.getUserId();
        exchangeService.verifyCode(merchantId, dto.getCode(), dto.getType());
        return AjaxResult.success();
    }
}
