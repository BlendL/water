package com.youlu.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.ProfitRecords;

/**
 * 分润服务接口
 *
 * @author water
 */
public interface IProfitService extends IService<ProfitRecords> {

    /**
     * 订单完成后计算并发放分润
     * <p>
     * 包含三级分销分润和采购商城商家绑定业务员分润，
     * 幂等设计，同一订单不会重复发放。
     * </p>
     *
     * @param order 已完成订单
     */
    void calculateAndDistributeProfit(Orders order);
}
