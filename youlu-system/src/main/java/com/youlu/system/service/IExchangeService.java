package com.youlu.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.system.domain.ExchangeRecords;

import java.util.List;

/**
 * 星火商城兑换服务接口
 *
 * @author water
 */
public interface IExchangeService extends IService<ExchangeRecords> {

    /**
     * 用户使用星火值兑换商品
     *
     * @param userId    用户ID
     * @param productId 星火商城商品ID
     * @return 兑换记录（含核销码）
     * @throws com.youlu.common.exception.ServiceException 商品不存在/下架/库存不足/星火值不足时抛出
     */
    ExchangeRecords exchangeProduct(Long userId, Long productId);

    /**
     * 商家核销兑换码或抽奖码
     *
     * @param merchantId 商家ID（当前登录用户）
     * @param code       核销码
     * @param type       类型: exchange / lottery
     * @throws com.youlu.common.exception.ServiceException 核销码无效、已核销或无权限时抛出
     */
    void verifyCode(Long merchantId, String code, String type);

    /**
     * 查询用户未核销的兑换码列表
     *
     * @param userId 用户ID
     * @return 未核销的兑换记录列表
     */
    List<ExchangeRecords> listUserUnverifiedCodes(Long userId);
}
