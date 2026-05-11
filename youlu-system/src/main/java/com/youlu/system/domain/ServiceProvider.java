package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 服务商信息实体 service_provider
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("service_provider")
public class ServiceProvider extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 关联的sys_user用户ID */
    private Long userId;

    /** 服务商名称 */
    private String serviceName;

    /** 联系电话 */
    private String contactPhone;

    /** 服务区域 */
    private String region;

    /** 服务商余额（人民币） */
    private BigDecimal balance;
}
