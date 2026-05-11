package com.youlu.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.system.domain.ReplenishmentRequests;

/**
 * 补货服务接口
 * <p>
 * 包含商家→服务商补货、服务商→平台补货两种流程。
 * </p>
 *
 * @author water
 */
public interface IReplenishmentService extends IService<ReplenishmentRequests> {

    /**
     * 商家向服务商发起补货申请
     *
     * @param merchantId 商家用户ID
     * @param productId  商品ID
     * @param quantity   补货数量
     */
    void applyMerchantReplenish(Long merchantId, Long productId, Integer quantity);

    /**
     * 服务商确认商家补货申请
     * <p>
     * 确认后：服务商库存减少、商家库存增加、服务商余额增加服务商配送费。
     * </p>
     *
     * @param requestId          补货申请ID
     * @param serviceProviderId  服务商用户ID
     */
    void approveMerchantReplenish(Long requestId, Long serviceProviderId);

    /**
     * 服务商向平台发起补货申请
     *
     * @param serviceProviderId 服务商用户ID
     * @param productId         平台商品ID
     * @param quantity          补货数量
     */
    void applyServiceProviderReplenish(Long serviceProviderId, Long productId, Integer quantity);

    /**
     * 平台管理员审核服务商补货申请
     * <p>
     * 通过后：平台库存减少、服务商库存增加、服务商余额增加仓储费。
     * 拒绝后：状态更新为rejected。
     * </p>
     *
     * @param requestId     申请ID
     * @param approved      是否通过
     * @param rejectReason  拒绝原因（拒绝时填写）
     */
    void auditServiceProviderReplenish(Long requestId, boolean approved, String rejectReason);
}
