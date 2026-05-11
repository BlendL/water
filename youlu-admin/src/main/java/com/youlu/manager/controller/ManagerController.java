package com.youlu.manager.controller;

import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.manager.dto.AuditRequest;
import com.youlu.manager.dto.ServiceProviderCreateRequest;
import com.youlu.manager.dto.UserIdentityDebugRequest;
import com.youlu.system.domain.DeliveryApplication;
import com.youlu.system.domain.MerchantApplication;
import com.youlu.system.domain.PromoterApplication;
import com.youlu.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理后台接口（管理员调用）
 *
 * @author water
 */
@RestController
@RequestMapping("/manager")
public class ManagerController extends BaseController {

    @Autowired
    private ISysUserService sysUserService;

    /**
     * 用户列表（含角色）
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/user/list")
    public TableDataInfo userList(SysUser user) {
        startPage();
        List<SysUser> list = sysUserService.selectUserList(user);
        for (SysUser u : list) {
            u.setRoleCodes(sysUserService.getUserRoleCodes(u.getUserId()));
        }
        return getDataTable(list);
    }

    /**
     * 商家申请列表
     */
    @PreAuthorize("@ss.hasPermi('system:audit:merchant')")
    @GetMapping("/audit/merchant/list")
    public TableDataInfo merchantApplicationList(MerchantApplication application) {
        startPage();
        List<MerchantApplication> list = sysUserService.selectMerchantApplicationList(application);
        return getDataTable(list);
    }

    /**
     * 配送员申请列表
     */
    @PreAuthorize("@ss.hasPermi('system:audit:delivery')")
    @GetMapping("/audit/delivery/list")
    public TableDataInfo deliveryApplicationList(DeliveryApplication application) {
        startPage();
        List<DeliveryApplication> list = sysUserService.selectDeliveryApplicationList(application);
        return getDataTable(list);
    }

    /**
     * 推广员申请列表
     * 默认查询已支付待审核记录
     */
    @PreAuthorize("@ss.hasPermi('system:audit:promoter')")
    @GetMapping("/audit/promoter/list")
    public TableDataInfo promoterApplicationList(PromoterApplication application) {
        startPage();
        if (application.getStatus() == null || application.getStatus().trim().isEmpty()) {
            application.setStatus("pending_audit");
        }
        List<PromoterApplication> list = sysUserService.selectPromoterApplicationList(application);
        return getDataTable(list);
    }

    /**
     * 审核推广员申请
     */
    @PreAuthorize("@ss.hasPermi('system:audit:promoter')")
    @Log(title = "审核推广员", businessType = BusinessType.UPDATE)
    @PostMapping("/audit/promoter")
    public AjaxResult auditPromoter(@RequestBody AuditRequest request) {
        String auditBy = getUsername();
        sysUserService.auditApplication("promoter", request.getApplicationId(),
                request.getApproved(), request.getRejectReason(), auditBy);
        return AjaxResult.success();
    }

    /**
     * 审核商家申请
     */
    @PreAuthorize("@ss.hasPermi('system:audit:merchant')")
    @Log(title = "审核商家", businessType = BusinessType.UPDATE)
    @PostMapping("/audit/merchant")
    public AjaxResult auditMerchant(@RequestBody AuditRequest request) {
        String auditBy = getUsername();
        sysUserService.auditApplication("merchant", request.getApplicationId(),
                request.getApproved(), request.getRejectReason(), auditBy);
        return AjaxResult.success();
    }

    /**
     * 审核配送员申请
     */
    @PreAuthorize("@ss.hasPermi('system:audit:delivery')")
    @Log(title = "审核配送员", businessType = BusinessType.UPDATE)
    @PostMapping("/audit/delivery")
    public AjaxResult auditDelivery(@RequestBody AuditRequest request) {
        String auditBy = getUsername();
        sysUserService.auditApplication("delivery", request.getApplicationId(),
                request.getApproved(), request.getRejectReason(), auditBy);
        return AjaxResult.success();
    }

    /**
     * 开发阶段测试：直接授予用户身份
     */
    @Log(title = "开发测试-切换用户身份", businessType = BusinessType.UPDATE)
    @PostMapping("/debug/user/identity")
    public AjaxResult debugGrantIdentity(@RequestBody UserIdentityDebugRequest request) {
        sysUserService.debugGrantIdentity(request.getUserId(), request.getIdentity());
        return AjaxResult.success();
    }

    /**
     * 创建服务商
     */
    @PreAuthorize("@ss.hasPermi('system:serviceProvider:add')")
    @Log(title = "创建服务商", businessType = BusinessType.INSERT)
    @PostMapping("/service-provider/create")
    public AjaxResult createServiceProvider(@RequestBody ServiceProviderCreateRequest request) {
        Long id = sysUserService.createServiceProvider(
                request.getUserName(),
                request.getPassword(),
                request.getNickName(),
                request.getServiceName(),
                request.getContactPhone(),
                request.getRegion()
        );
        return AjaxResult.success(id);
    }
}
