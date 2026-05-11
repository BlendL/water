package com.youlu.manager.dto;

import lombok.Data;

/**
 * 审核请求DTO
 *
 * @author water
 */
@Data
public class AuditRequest {

    /** 申请ID */
    private Long applicationId;

    /** 是否通过 */
    private Boolean approved;

    /** 拒绝原因（当approved=false时必填） */
    private String rejectReason;
}
