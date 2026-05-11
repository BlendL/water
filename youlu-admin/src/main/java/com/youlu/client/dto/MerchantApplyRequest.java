package com.youlu.client.dto;

import lombok.Data;

/**
 * 商家申请请求DTO
 *
 * @author water
 */
@Data
public class MerchantApplyRequest {

    /** 营业执照图片路径 */
    private String businessLicense;

    /** 身份证正面 */
    private String idCardFront;

    /** 身份证背面 */
    private String idCardBack;

    /** 门店照片 */
    private String storePhoto;

    /** 选择的服务商ID */
    private Long serviceProviderId;

    /** 关联的业务员ID */
    private Long promoterId;
}
