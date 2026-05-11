package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 补货申请请求DTO
 *
 * @author water
 */
@Data
public class ReplenishApplyDTO {

    /** 商品ID（关联products_exchange.id） */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /** 补货数量 */
    @NotNull(message = "补货数量不能为空")
    @Min(value = 1, message = "补货数量不能小于1")
    private Integer quantity;
}
