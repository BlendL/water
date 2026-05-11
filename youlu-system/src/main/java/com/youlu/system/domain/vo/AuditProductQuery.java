package com.youlu.system.domain.vo;

import lombok.Data;

/**
 * 待审核商品查询条件
 *
 * @author water
 */
@Data
public class AuditProductQuery {

    private String mallType;

    private String name;

    private String createBy;

    private String auditStatus;
}
