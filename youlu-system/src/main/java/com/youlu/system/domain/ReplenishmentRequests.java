package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 补货申请表实体 replenishment_requests
 * <p>
 * 记录商家→服务商和服务商→平台两种补货流程的申请信息。
 * </p>
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("replenishment_requests")
public class ReplenishmentRequests extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 补货类型: merchant_to_service_provider, service_provider_to_platform */
    private String type;

    /** 请求方ID（商家用户ID或服务商用户ID） */
    private Long requesterId;

    /** 接收方ID（服务商用户ID或平台固定为0） */
    private Long receiverId;

    /** 商品ID（关联products_exchange.id） */
    private Long productId;

    /** 商品名称（冗余存储，便于查询展示） */
    private String productName;

    /** 补货数量 */
    private Integer quantity;

    /** 补货费率（服务商配送费或仓储费单价，从商品表读取后冗余存储） */
    private BigDecimal feeRate;

    /** 总费用（feeRate × quantity） */
    private BigDecimal totalFee;

    /** 状态: pending, approved, rejected, completed */
    private String status;

    /** 拒绝原因 */
    private String rejectReason;

    /** 审核时间 */
    private Date auditTime;

    /** 审核人 */
    private String auditBy;

    /** 完成时间 */
    private Date completeTime;

    /** 删除标志 */
    private String delFlag;
}
