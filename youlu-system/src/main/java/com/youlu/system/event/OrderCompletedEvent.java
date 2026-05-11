package com.youlu.system.event;

import com.youlu.system.domain.Orders;
import org.springframework.context.ApplicationEvent;

/**
 * 订单完成事件
 *
 * @author water
 */
public class OrderCompletedEvent extends ApplicationEvent {

    private final Orders order;

    public OrderCompletedEvent(Orders order) {
        super(order);
        this.order = order;
    }

    public Orders getOrder() {
        return order;
    }
}
