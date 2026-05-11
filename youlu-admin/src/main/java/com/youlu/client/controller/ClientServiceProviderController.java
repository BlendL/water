package com.youlu.client.controller;

import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.system.service.IServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 用户端 - 服务商列表
 * <p>
 * 提供可用的服务商列表，供商家申请入驻时选择绑定服务商。
 * </p>
 *
 * @author water
 */
@RestController
@RequestMapping("/client")
public class ClientServiceProviderController extends BaseController {

    @Autowired
    private IServiceProviderService serviceProviderService;

    /**
     * 获取可用的服务商列表
     * <p>
     * 返回所有状态正常、角色审核通过的服务商信息，供商家申请时选择。
     * </p>
     *
     * @return 服务商列表（userId、serviceName、contactPhone、region 等）
     */
    @GetMapping("/service-providers")
    public AjaxResult listServiceProviders() {
        List<Map<String, Object>> list = serviceProviderService.listActiveServiceProviders();
        return AjaxResult.success(list);
    }
}
