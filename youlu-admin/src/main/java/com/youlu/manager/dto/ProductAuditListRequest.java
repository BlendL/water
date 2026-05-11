package com.youlu.manager.dto;

import lombok.Data;

/**
 * 待审核商品查询请求
 *
 * @author water
 */
@Data
public class ProductAuditListRequest {

    private String mallType;

    private String name;

    private String createBy;

    private String auditStatus;
}
