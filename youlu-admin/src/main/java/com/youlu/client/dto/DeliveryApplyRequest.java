package com.youlu.client.dto;

import lombok.Data;

/**
 * 配送员申请请求DTO
 *
 * @author water
 */
@Data
public class DeliveryApplyRequest {

    /** 身份证正面 */
    private String idCardFront;

    /** 身份证背面 */
    private String idCardBack;

    /** 健康证图片 */
    private String healthCert;
}
