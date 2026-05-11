package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 抽奖日志表 lottery_logs
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lottery_logs")
public class LotteryLogs extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 奖品ID */
    private Long prizeId;

    /** 奖品名称（冗余） */
    private String prizeName;

    /** 核销码（唯一） */
    private String exchangeCode;

    /** 状态: 0未核销, 1已核销 */
    private String status;

    /** 抽奖日期（用于每天次数限制） */
    private Date drawDate;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;
}
