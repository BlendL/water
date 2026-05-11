package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 管理员手动发放星火值请求DTO
 *
 * @author water
 */
@Data
public class StarPointGrantDTO {

    /** 目标用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 发放数量 */
    @NotNull(message = "发放数量不能为空")
    @Min(value = 1, message = "发放数量必须大于0")
    private Long amount;

    /** 备注 */
    private String remark;
}
