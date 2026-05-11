package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 奖品表（抽奖奖池） lottery_products
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lottery_products")
public class LotteryProducts extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 奖品名称 */
    private String name;

    /** 奖品描述 */
    private String description;

    /** 库存 */
    private Integer stock;

    /** 中奖概率（百分数，例如 5.0000 表示5%） */
    private BigDecimal probability;

    /** 奖品图片URL */
    private String imageUrl;

    /** 领奖地址（线下核销） */
    private String redemptionAddress;

    /** 联系电话 */
    private String contactPhone;

    /** 状态: 0禁用, 1启用 */
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;
}
