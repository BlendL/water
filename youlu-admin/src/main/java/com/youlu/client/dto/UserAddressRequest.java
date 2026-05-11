package com.youlu.client.dto;

import lombok.Data;

/**
 * 用户地址保存请求
 *
 * @author water
 */
@Data
public class UserAddressRequest {

    private String receiverName;

    private String receiverPhone;

    private String province;

    private String city;

    private String district;

    private String detailAddress;

    private Integer isDefault;
}
