package com.youlu.manager.dto;

import lombok.Data;

/**
 * 开发测试用身份切换请求
 *
 * @author water
 */
@Data
public class UserIdentityDebugRequest {

    private Long userId;

    private String identity;
}
