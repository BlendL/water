package com.youlu.manager.dto;

import lombok.Data;

/**
 * 商品审核拒绝请求
 *
 * @author water
 */
@Data
public class ProductAuditRejectRequest {

    private String mallType;

    private Long id;

    private String rejectReason;
}
