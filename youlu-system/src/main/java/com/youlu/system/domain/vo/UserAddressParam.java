package com.youlu.system.domain.vo;

import lombok.Data;

/**
 * 用户地址保存参数
 *
 * @author water
 */
@Data
public class UserAddressParam {

    private String receiverName;

    private String receiverPhone;

    private String province;

    private String city;

    private String district;

    private String detailAddress;

    private Integer isDefault;
}
