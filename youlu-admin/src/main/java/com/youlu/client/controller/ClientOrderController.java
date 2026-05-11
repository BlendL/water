package com.youlu.client.controller;

import com.youlu.client.dto.CartItemDTO;
import com.youlu.client.dto.CreateOrderDTO;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.vo.CreateOrderParam;
import com.youlu.system.domain.vo.OrderDetailView;
import com.youlu.system.domain.vo.OrderItemParam;
import com.youlu.system.service.IOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端订单接口
 *
 * @author water
 */
@RestController
@RequestMapping("/client/orders")
public class ClientOrderController extends BaseController {

    @Autowired
    private IOrdersService ordersService;

    @PostMapping
    public AjaxResult create(@RequestBody CreateOrderDTO dto) {
        CreateOrderParam param = new CreateOrderParam();
        param.setMerchantId(dto.getMerchantId());
        param.setDeliveryMode(dto.getDeliveryMode());
        param.setAddressId(dto.getAddressId());
        param.setRemark(dto.getRemark());
        List<OrderItemParam> items = new ArrayList<>();
        if (dto.getItems() != null) {
            for (CartItemDTO item : dto.getItems()) {
                OrderItemParam orderItemParam = new OrderItemParam();
                orderItemParam.setProductId(item.getProductId());
                orderItemParam.setMallType(item.getMallType());
                orderItemParam.setQuantity(item.getQuantity());
                items.add(orderItemParam);
            }
        }
        param.setItems(items);
        PayParam payParam = ordersService.createOrder(SecurityUtils.getUserId(), param);
        return AjaxResult.success(payParam);
    }

    @GetMapping
    public TableDataInfo list(@RequestParam(required = false) String status) {
        startPage();
        List<Orders> list = ordersService.selectUserOrders(SecurityUtils.getUserId(), status);
        return getDataTable(list);
    }

    @GetMapping("/{orderNo}")
    public AjaxResult detail(@PathVariable String orderNo) {
        OrderDetailView detail = ordersService.selectUserOrderDetail(SecurityUtils.getUserId(), orderNo);
        return AjaxResult.success(detail);
    }

    @PutMapping("/{orderNo}/cancel")
    public AjaxResult cancel(@PathVariable String orderNo) {
        ordersService.cancelOrder(SecurityUtils.getUserId(), orderNo);
        return AjaxResult.success();
    }

    @PutMapping("/{orderNo}/confirm")
    public AjaxResult confirm(@PathVariable String orderNo) {
        ordersService.confirmReceive(SecurityUtils.getUserId(), orderNo);
        return AjaxResult.success();
    }
}
