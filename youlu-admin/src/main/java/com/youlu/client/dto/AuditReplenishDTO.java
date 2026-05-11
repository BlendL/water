package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 补货审核请求DTO（管理员审核服务商→平台补货）
 *
 * @author water
 */
@Data
public class AuditReplenishDTO {

    /** 补货申请ID */
    @NotNull(message = "申请ID不能为空")
    private Long id;

    /** 是否通过 */
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    /** 拒绝原因（approved=false时建议填写） */
    private String rejectReason;
}
