package com.youlu.client.dto;

import lombok.Data;

/**
 * 微信小程序登录请求DTO
 *
 * @author water
 */
@Data
public class WxLoginRequest {

    /** 微信登录凭证 */
    private String code;

    /** 邀请码（可选） */
    private String inviteCode;

    private String userId;
}
