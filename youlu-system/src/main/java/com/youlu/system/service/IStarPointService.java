package com.youlu.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.system.domain.StarPointRecord;

import java.util.List;

/**
 * 星火值服务接口
 *
 * @author water
 */
public interface IStarPointService extends IService<StarPointRecord> {

    /**
     * 增加用户星火值并记录流水（使用CAS防止并发问题）
     *
     * @param userId    用户ID
     * @param amount    增加数量（必须为正数）
     * @param type      变动类型（order, invite, purchase, activity, vip_gift, exchange_reward, transfer_in）
     * @param relatedId 关联业务ID（订单号等）
     * @param remark    备注说明
     */
    void increaseStarPoints(Long userId, Long amount, String type, String relatedId, String remark);

    /**
     * 扣减用户星火值并记录流水（使用CAS防止并发超扣）
     *
     * @param userId    用户ID
     * @param amount    扣减数量（必须为正数）
     * @param type      变动类型（exchange, lottery, transfer_out）
     * @param relatedId 关联业务ID
     * @param remark    备注说明
     * @throws com.youlu.common.exception.ServiceException 余额不足时抛出
     */
    void decreaseStarPoints(Long userId, Long amount, String type, String relatedId, String remark);

    /**
     * 转赠星火值（从一个用户转到另一个用户，无手续费）
     *
     * @param fromUserId 转出用户ID
     * @param toUserId   转入用户ID
     * @param amount     转赠数量（必须为正数）
     * @throws com.youlu.common.exception.ServiceException 余额不足或用户不存在时抛出
     */
    void transferStarPoints(Long fromUserId, Long toUserId, Long amount);

    /**
     * 查询用户星火值余额
     *
     * @param userId 用户ID
     * @return 星火值余额
     */
    Long getUserStarPoints(Long userId);

    /**
     * 查询用户星火值流水列表
     *
     * @param userId 用户ID
     * @param type   类型（可选）
     * @return 流水记录列表
     */
    List<StarPointRecord> listUserRecords(Long userId, String type);
}
