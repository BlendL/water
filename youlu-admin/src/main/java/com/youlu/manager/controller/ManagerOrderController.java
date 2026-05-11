package com.youlu.manager.controller;

import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.manager.dto.OrderRefundRequest;
import com.youlu.system.domain.Orders;
import com.youlu.system.service.IOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端订单接口
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/orders")
public class ManagerOrderController extends BaseController {

    @Autowired
    private IOrdersService ordersService;

    @PreAuthorize("@ss.hasPermi('system:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String orderNo,
                              @RequestParam(required = false) Long userId,
                              @RequestParam(required = false) Long merchantId,
                              @RequestParam(required = false) Long serviceProviderId,
                              @RequestParam(required = false) String deliveryType,
                              @RequestParam(required = false) String status) {
        startPage();
        List<Orders> list = ordersService.selectAdminOrders(orderNo, userId, merchantId, status);
        list.removeIf(item -> (serviceProviderId != null && !serviceProviderId.equals(item.getServiceProviderId()))
                || (deliveryType != null && !deliveryType.equals(item.getDeliveryType())));
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('system:order:refund')")
    @Log(title = "订单退款", businessType = BusinessType.UPDATE)
    @PostMapping("/refund")
    public AjaxResult refund(@RequestBody OrderRefundRequest request) {
        ordersService.refundOrder(request.getOrderNo(), getUsername());
        return AjaxResult.success();
    }
}
