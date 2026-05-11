package com.youlu.system.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单参数
 *
 * @author water
 */
@Data
public class CreateOrderParam {

    private Long merchantId;

    private String deliveryMode;

    private Long addressId;

    private String remark;

    private List<OrderItemParam> items;
}
