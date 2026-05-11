package com.youlu.common.core.domain;

import lombok.Data;

@Data
public class WxBindVo {
    //微信openId
    private String wxOpenId;
    //账号
    private String username;
    //密码
    private String password;
}