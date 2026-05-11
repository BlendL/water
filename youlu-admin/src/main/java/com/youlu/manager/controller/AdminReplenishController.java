package com.youlu.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.client.dto.AuditReplenishDTO;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.system.domain.ReplenishmentRequests;
import com.youlu.system.service.IReplenishmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理后台 - 补货审核
 * <p>
 * 管理员审核服务商向平台发起的补货申请。
 * </p>
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/replenish")
public class AdminReplenishController extends BaseController {

    @Autowired
    private IReplenishmentService replenishmentService;

    /**
     * 平台补货申请列表（服务商→平台）
     *
     * @param status 状态筛选（可选）: pending, approved, rejected, completed
     * @return 分页的补货申请列表
     */
    @PreAuthorize("@ss.hasPermi('system:replenish:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String status) {
        startPage();
        LambdaQueryWrapper<ReplenishmentRequests> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReplenishmentRequests::getType, "service_provider_to_platform")
                .eq(ReplenishmentRequests::getDelFlag, "0");
        if (status != null && !status.isEmpty()) {
            wrapper.eq(ReplenishmentRequests::getStatus, status);
        }
        wrapper.orderByDesc(ReplenishmentRequests::getCreateTime);
        List<ReplenishmentRequests> list = replenishmentService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 审核服务商补货申请
     * <p>
     * 通过：平台库存减少、服务商库存增加、服务商余额增加（仓储费）。
     * 拒绝：记录拒绝原因，状态变更为 rejected。
     * </p>
     *
     * @param dto 审核参数（申请ID、是否通过、拒绝原因）
     */
    @PreAuthorize("@ss.hasPermi('system:replenish:audit')")
    @Log(title = "审核服务商补货申请", businessType = BusinessType.UPDATE)
    @PostMapping("/audit")
    public AjaxResult audit(@Valid @RequestBody AuditReplenishDTO dto) {
        replenishmentService.auditServiceProviderReplenish(dto.getId(), dto.getApproved(), dto.getRejectReason());
        return AjaxResult.success();
    }
}
