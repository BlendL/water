package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 提现审核请求DTO
 *
 * @author water
 */
@Data
public class AuditWithdrawDTO {

    /** 提现申请ID */
    @NotNull(message = "申请ID不能为空")
    private Long id;

    /** 审核状态: approved / rejected */
    @NotBlank(message = "审核状态不能为空")
    private String status;

    /** 拒绝原因（status=rejected时必填） */
    private String rejectReason;
}
