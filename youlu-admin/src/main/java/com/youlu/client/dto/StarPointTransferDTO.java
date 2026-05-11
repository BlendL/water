package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 星火值转赠请求DTO
 *
 * @author water
 */
@Data
public class StarPointTransferDTO {

    /** 接收用户ID */
    @NotNull(message = "接收用户ID不能为空")
    private Long toUserId;

    /** 转赠数量 */
    @NotNull(message = "转赠数量不能为空")
    @Min(value = 1, message = "转赠数量必须大于0")
    private Long amount;
}
