package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 星火商城兑换记录表 exchange_records
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_records")
public class ExchangeRecords extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 兑换用户ID */
    private Long userId;

    /** 商品ID（关联星火商城商品表） */
    private Long productId;

    /** 商品名称（冗余） */
    private String productName;

    /** 消耗星火值 */
    private Long exchangePoints;

    /** 核销码（唯一） */
    private String exchangeCode;

    /** 核销商家ID */
    private Long merchantId;

    /** 状态: 0未核销, 1已核销 */
    private String status;

    /** 核销时间 */
    private Date verifyTime;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;
}
