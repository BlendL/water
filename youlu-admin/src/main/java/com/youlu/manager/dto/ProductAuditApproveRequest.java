package com.youlu.manager.dto;

import lombok.Data;

/**
 * 商品审核通过请求
 *
 * @author water
 */
@Data
public class ProductAuditApproveRequest {

    private String mallType;

    private Long id;
}
