package com.youlu.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.client.dto.ReplenishApplyDTO;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.MerchantApplication;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.ReplenishmentRequests;
import com.youlu.system.mapper.MerchantApplicationMapper;
import com.youlu.system.mapper.OrdersMapper;
import com.youlu.system.mapper.ReplenishmentRequestsMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.service.IReplenishmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 服务商端 - 补货与报表
 * <p>
 * 提供以下能力：
 * 1. 处理商家发起的补货申请（查看列表、确认）
 * 2. 向平台发起补货申请
 * 3. 查看关联商家列表
 * 4. 查看补货记录（所有类型）
 * 5. 查看配送订单列表（大额订单）
 * 6. 财务汇总
 * </p>
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/service-provider")
public class ServiceProviderReplenishController extends BaseController {

    @Autowired
    private IReplenishmentService replenishmentService;

    @Autowired
    private ReplenishmentRequestsMapper replenishmentRequestsMapper;

    @Autowired
    private MerchantApplicationMapper merchantApplicationMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    // ========== 补货申请处理 ==========

    /**
     * 服务商收到的补货申请列表（商家→服务商）
     *
     * @return 分页的补货申请列表
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @GetMapping("/replenish/requests")
    public TableDataInfo getReplenishRequests() {
        Long spId = SecurityUtils.getUserId();
        startPage();
        LambdaQueryWrapper<ReplenishmentRequests> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReplenishmentRequests::getReceiverId, spId)
                .eq(ReplenishmentRequests::getType, "merchant_to_service_provider")
                .eq(ReplenishmentRequests::getDelFlag, "0")
                .orderByDesc(ReplenishmentRequests::getCreateTime);
        List<ReplenishmentRequests> list = replenishmentService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 服务商确认补货（同意商家的补货申请）
     * <p>
     * 确认后：服务商库存减少，商家库存增加，服务商余额增加（服务商配送费）。
     * </p>
     *
     * @param requestId 补货申请ID
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @Log(title = "服务商确认补货", businessType = BusinessType.UPDATE)
    @PutMapping("/replenish/confirm/{requestId}")
    public AjaxResult confirmReplenish(@PathVariable Long requestId) {
        Long spId = SecurityUtils.getUserId();
        replenishmentService.approveMerchantReplenish(requestId, spId);
        return AjaxResult.success();
    }

    /**
     * 服务商向平台发起补货申请
     * <p>
     * 选择平台商品（merchant_id=0）和数量，提交补货申请。
     * 审核通过后服务商获得仓储费收入。
     * </p>
     *
     * @param dto 补货信息（平台商品ID、数量）
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @Log(title = "服务商向平台发起补货", businessType = BusinessType.INSERT)
    @PostMapping("/replenish/to-platform")
    public AjaxResult applyToPlatform(@Valid @RequestBody ReplenishApplyDTO dto) {
        Long spId = SecurityUtils.getUserId();
        replenishmentService.applyServiceProviderReplenish(spId, dto.getProductId(), dto.getQuantity());
        return AjaxResult.success();
    }

    // ========== 服务商报表 ==========

    /**
     * 服务商关联的商家列表
     * <p>
     * 查询 merchant_application 中 service_provider_id 等于当前服务商ID且已审核通过的商家。
     * </p>
     *
     * @return 关联商家列表
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @GetMapping("/merchants")
    public AjaxResult listMerchants() {
        Long spId = SecurityUtils.getUserId();
        LambdaQueryWrapper<MerchantApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantApplication::getServiceProviderId, spId)
                .eq(MerchantApplication::getStatus, "approved")
                .eq(MerchantApplication::getDelFlag, "0");
        List<MerchantApplication> merchants = merchantApplicationMapper.selectList(wrapper);
        return AjaxResult.success(merchants);
    }

    /**
     * 服务商补货记录（包括商家补货和服务商向平台补货）
     *
     * @return 分页的补货记录列表
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @GetMapping("/replenish/records")
    public TableDataInfo listReplenishRecords() {
        Long spId = SecurityUtils.getUserId();
        startPage();
        LambdaQueryWrapper<ReplenishmentRequests> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .eq(ReplenishmentRequests::getReceiverId, spId)
                .eq(ReplenishmentRequests::getType, "merchant_to_service_provider")
                .or()
                .eq(ReplenishmentRequests::getRequesterId, spId)
                .eq(ReplenishmentRequests::getType, "service_provider_to_platform"));
        wrapper.eq(ReplenishmentRequests::getDelFlag, "0")
                .orderByDesc(ReplenishmentRequests::getCreateTime);
        List<ReplenishmentRequests> list = replenishmentService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 服务商配送订单列表（大额订单，≥10件由服务商配送）
     *
     * @return 分页的配送订单列表
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @GetMapping("/delivery-orders")
    public TableDataInfo listDeliveryOrders() {
        Long spId = SecurityUtils.getUserId();
        startPage();
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getServiceProviderId, spId)
                .eq(Orders::getDeliveryType, "service_provider_delivery")
                .eq(Orders::getDelFlag, "0")
                .orderByDesc(Orders::getCreateTime);
        List<Orders> list = ordersMapper.selectList(wrapper);
        return getDataTable(list);
    }

    /**
     * 服务商财务汇总
     * <p>
     * 包含：当前余额、补货收入（服务商配送费+仓储费）、配送费收入。
     * </p>
     *
     * @return 财务汇总数据
     */
    @PreAuthorize("@ss.hasRole('service_provider')")
    @GetMapping("/financial-report")
    public AjaxResult financialReport() {
        Long spId = SecurityUtils.getUserId();
        SysUser spUser = sysUserMapper.selectUserById(spId);
        BigDecimal currentBalance = spUser.getBalance() != null ? spUser.getBalance() : BigDecimal.ZERO;
        BigDecimal totalReplenishIncome = getTotalReplenishIncome(spId);
        BigDecimal totalDeliveryIncome = getTotalDeliveryIncome(spId);

        Map<String, BigDecimal> report = new HashMap<>();
        report.put("currentBalance", currentBalance);
        report.put("totalReplenishIncome", totalReplenishIncome);
        report.put("totalDeliveryIncome", totalDeliveryIncome);
        report.put("totalIncome", totalReplenishIncome.add(totalDeliveryIncome));
        return AjaxResult.success(report);
    }

    /**
     * 统计补货收入（已完成的补货申请总费用）
     */
    private BigDecimal getTotalReplenishIncome(Long spId) {
        LambdaQueryWrapper<ReplenishmentRequests> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .eq(ReplenishmentRequests::getReceiverId, spId)
                .eq(ReplenishmentRequests::getType, "merchant_to_service_provider")
                .or()
                .eq(ReplenishmentRequests::getRequesterId, spId)
                .eq(ReplenishmentRequests::getType, "service_provider_to_platform"));
        wrapper.eq(ReplenishmentRequests::getStatus, "completed")
                .eq(ReplenishmentRequests::getDelFlag, "0");
        List<ReplenishmentRequests> list = replenishmentService.list(wrapper);
        return list.stream()
                .map(r -> r.getTotalFee() != null ? r.getTotalFee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 统计配送费收入（已完成的大额订单配送费）
     */
    private BigDecimal getTotalDeliveryIncome(Long spId) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getServiceProviderId, spId)
                .eq(Orders::getDeliveryType, "service_provider_delivery")
                .eq(Orders::getStatus, "4")
                .eq(Orders::getDelFlag, "0");
        List<Orders> list = ordersMapper.selectList(wrapper);
        return list.stream()
                .map(o -> o.getDeliveryFee() != null ? o.getDeliveryFee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
