package com.youlu.manager.dto;

import lombok.Data;

/**
 * 创建服务商请求DTO
 *
 * @author water
 */
@Data
public class ServiceProviderCreateRequest {

    /** 用户名 */
    private String userName;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickName;

    /** 服务商名称 */
    private String serviceName;

    /** 联系电话 */
    private String contactPhone;

    /** 服务区域 */
    private String region;
}
