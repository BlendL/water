package com.youlu.common.core.domain.model;

import com.youlu.common.core.domain.WechatMPLoginParams;
import com.youlu.common.enums.LoginType;
import lombok.Data;
import lombok.NonNull;

/**
 * 用户登录对象
 *
 * @author ruoyi
 */
@Data
public class LoginBody {
    /**
     * 用户名
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 验证码
     */
    private String code;

    /**
     * 唯一标识
     */
    private String uuid;

    /**
     * 微信登录信息
     */
    private WechatMPLoginParams params;

    /**
     * 登录类型
     */

    private LoginType loginType;
}
