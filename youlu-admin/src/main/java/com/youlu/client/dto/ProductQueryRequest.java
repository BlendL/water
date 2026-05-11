package com.youlu.client.dto;

import lombok.Data;

/**
 * 客户端商品查询参数
 *
 * @author water
 */
@Data
public class ProductQueryRequest {

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
