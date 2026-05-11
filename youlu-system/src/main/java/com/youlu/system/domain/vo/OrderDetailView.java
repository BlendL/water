package com.youlu.system.domain.vo;

import com.youlu.system.domain.OrderItems;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.UserAddress;
import lombok.Data;

import java.util.List;

/**
 * 订单详情视图
 *
 * @author water
 */
@Data
public class OrderDetailView {

    private Orders order;

    private UserAddress address;

    private List<OrderItems> items;
}
