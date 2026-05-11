package com.youlu.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.client.dto.AuditWithdrawDTO;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.system.domain.WithdrawRequests;
import com.youlu.system.service.IWithdrawService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理后台提现审核接口（提现列表、审核、标记已打款）
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/withdraw")
public class WithdrawAuditController extends BaseController {

    @Autowired
    private IWithdrawService withdrawService;

    /**
     * 查询提现申请列表（支持按状态筛选）
     *
     * @param status 提现状态（可选）: pending, approved, paid, rejected
     */
    @PreAuthorize("@ss.hasPermi('system:withdraw:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String status) {
        startPage();
        LambdaQueryWrapper<WithdrawRequests> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawRequests::getDelFlag, "0");
        if (status != null && !status.isEmpty()) {
            wrapper.eq(WithdrawRequests::getStatus, status);
        }
        wrapper.orderByDesc(WithdrawRequests::getCreateTime);
        List<WithdrawRequests> list = withdrawService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 审核提现申请（通过/拒绝）
     *
     * @param dto 审核参数（申请ID、审核状态、拒绝原因）
     */
    @PreAuthorize("@ss.hasPermi('system:withdraw:audit')")
    @Log(title = "审核提现申请", businessType = BusinessType.UPDATE)
    @PostMapping("/audit")
    public AjaxResult audit(@Valid @RequestBody AuditWithdrawDTO dto) {
        withdrawService.auditWithdraw(dto.getId(), dto.getStatus(), dto.getRejectReason());
        return AjaxResult.success();
    }

    /**
     * 标记已打款（线下转账完成后调用）
     *
     * @param id 提现申请ID
     */
    @PreAuthorize("@ss.hasPermi('system:withdraw:pay')")
    @Log(title = "标记提现已打款", businessType = BusinessType.UPDATE)
    @PostMapping("/mark-paid/{id}")
    public AjaxResult markPaid(@PathVariable Long id) {
        withdrawService.markAsPaid(id);
        return AjaxResult.success();
    }
}
