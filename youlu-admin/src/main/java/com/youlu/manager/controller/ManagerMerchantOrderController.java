package com.youlu.manager.controller;

import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.GrabOrderPool;
import com.youlu.system.domain.Orders;
import com.youlu.system.service.IOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商家端、配送员端与服务商端订单接口
 *
 * @author water
 */
@RestController
@RequestMapping("/manager")
public class ManagerMerchantOrderController extends BaseController {

    @Autowired
    private IOrdersService ordersService;

    @GetMapping("/merchant/orders/list")
    public TableDataInfo merchantOrders(@RequestParam(required = false) String status) {
        startPage();
        List<Orders> list = ordersService.selectMerchantOrders(SecurityUtils.getUserId(), status);
        return getDataTable(list);
    }

    @GetMapping("/service-provider/delivery-orders/list")
    public TableDataInfo serviceProviderOrders(@RequestParam(required = false) String status) {
        startPage();
        List<Orders> list = ordersService.selectServiceProviderOrders(SecurityUtils.getUserId(), status);
        return getDataTable(list);
    }

    @GetMapping("/delivery/grab-orders/list")
    public TableDataInfo grabOrders() {
        startPage();
        List<GrabOrderPool> list = ordersService.selectGrabOrderPoolList();
        return getDataTable(list);
    }

    @GetMapping("/delivery/orders/list")
    public TableDataInfo deliveryOrders(@RequestParam(required = false) String status) {
        startPage();
        List<Orders> list = ordersService.selectDeliveryOrders(SecurityUtils.getUserId(), status);
        return getDataTable(list);
    }

    @Log(title = "商家确认订单", businessType = BusinessType.UPDATE)
    @PutMapping("/merchant/orders/confirm/{orderNo}")
    public AjaxResult merchantConfirm(@PathVariable String orderNo) {
        ordersService.merchantConfirmOrder(orderNo, SecurityUtils.getUserId());
        return AjaxResult.success();
    }

    @Log(title = "商家拒绝订单", businessType = BusinessType.UPDATE)
    @PutMapping("/merchant/orders/reject/{orderNo}")
    public AjaxResult merchantReject(@PathVariable String orderNo,
                                     @RequestParam(required = false) String reason) {
        ordersService.merchantRejectOrder(orderNo, SecurityUtils.getUserId(), reason);
        return AjaxResult.success();
    }

    @Log(title = "配送员抢单", businessType = BusinessType.UPDATE)
    @PutMapping("/delivery/grab/{orderNo}")
    public AjaxResult grabOrder(@PathVariable String orderNo) {
        ordersService.grabOrder(orderNo, SecurityUtils.getUserId());
        return AjaxResult.success();
    }

    @Log(title = "配送员完成配送", businessType = BusinessType.UPDATE)
    @PutMapping("/delivery/orders/complete/{orderNo}")
    public AjaxResult deliveryComplete(@PathVariable String orderNo) {
        ordersService.deliveryCompleteOrder(orderNo, SecurityUtils.getUserId());
        return AjaxResult.success();
    }

    @Log(title = "服务商开始配送", businessType = BusinessType.UPDATE)
    @PutMapping("/service-provider/delivery-orders/start/{orderNo}")
    public AjaxResult serviceProviderDeliver(@PathVariable String orderNo) {
        ordersService.serviceProviderDeliverOrder(orderNo, SecurityUtils.getUserId());
        return AjaxResult.success();
    }

    @Log(title = "服务商完成配送", businessType = BusinessType.UPDATE)
    @PutMapping("/service-provider/delivery-orders/complete/{orderNo}")
    public AjaxResult serviceProviderComplete(@PathVariable String orderNo) {
        ordersService.serviceProviderCompleteOrder(orderNo, SecurityUtils.getUserId());
        return AjaxResult.success();
    }
}
