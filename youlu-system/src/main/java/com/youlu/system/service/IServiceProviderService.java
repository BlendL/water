package com.youlu.system.service;

import java.util.List;
import java.util.Map;

/**
 * 服务商服务接口
 * <p>
 * 提供服务商相关查询能力，如获取活跃服务商列表。
 * </p>
 *
 * @author water
 */
public interface IServiceProviderService {

    /**
     * 获取可用的服务商列表（供商家申请时选择绑定）
     *
     * @return 服务商列表，包含 userId、serviceName、contactPhone 等信息
     */
    List<Map<String, Object>> listActiveServiceProviders();
}
