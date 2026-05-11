package com.youlu.client.dto;

import lombok.Data;

/**
 * 用户信息响应DTO
 *
 * @author water
 */
@Data
public class UserInfoResponse {

    private Long userId;
    private String userName;
    private String nickName;
    private String avatarUrl;
    private Integer isVip;
    private java.util.Date vipExpireTime;
    private Long starPoints;
    private java.math.BigDecimal balance;
    private String inviteCode;
    private Long parentId;
    private java.util.List<String> roleCodes;
}
