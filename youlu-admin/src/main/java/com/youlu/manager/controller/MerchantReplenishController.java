package com.youlu.manager.controller;

import com.youlu.client.dto.ReplenishApplyDTO;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.service.IReplenishmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 商家端 - 补货管理
 * <p>
 * 商家向绑定的服务商发起补货申请。
 * </p>
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/merchant")
public class MerchantReplenishController extends BaseController {

    @Autowired
    private IReplenishmentService replenishmentService;

    /**
     * 商家发起补货申请
     * <p>
     * 商家选择自己上架的商品和数量，向绑定的服务商发起补货申请。
     * 申请提交后状态为 pending，等待服务商确认。
     * </p>
     *
     * @param dto 补货信息（商品ID、数量）
     */
    @PreAuthorize("@ss.hasRole('merchant')")
    @Log(title = "商家发起补货申请", businessType = BusinessType.INSERT)
    @PostMapping("/replenish/request")
    public AjaxResult applyReplenish(@Valid @RequestBody ReplenishApplyDTO dto) {
        Long merchantId = SecurityUtils.getUserId();
        replenishmentService.applyMerchantReplenish(merchantId, dto.getProductId(), dto.getQuantity());
        return AjaxResult.success();
    }
}
