package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 分润流水记录实体 profit_records
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("profit_records")
public class ProfitRecords extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 获得分润的用户ID */
    private Long userId;

    /** 订单ID（关联orders.id） */
    private Long orderId;

    /** 订单号（冗余） */
    private String orderNo;

    /** 分润角色: promoter, manager, director, merchant_binding */
    private String roleCode;

    /** 分润类型: order_profit, management_bonus, merchant_binding_bonus */
    private String type;

    /** 分润金额（人民币） */
    private BigDecimal amount;

    /** 订单商品价格（分润基数） */
    private BigDecimal orderAmount;

    /** 删除标志 */
    private String delFlag;
}
