package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.system.domain.ServiceProvider;
import com.youlu.system.domain.UserRoleRel;
import com.youlu.system.mapper.ServiceProviderMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.mapper.UserRoleRelMapper;
import com.youlu.system.service.IServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 服务商服务实现
 * <p>
 * 通过 user_role_rel 表查询 role_code='service_provider' 的用户，
 * 再关联 service_provider 扩展表获取服务商详细信息。
 * </p>
 *
 * @author water
 */
@Service
public class ServiceProviderServiceImpl implements IServiceProviderService {

    @Autowired
    private UserRoleRelMapper userRoleRelMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ServiceProviderMapper serviceProviderMapper;

    @Override
    public List<Map<String, Object>> listActiveServiceProviders() {
        // 查询所有角色为 service_provider 且审核通过的用户ID
        LambdaQueryWrapper<UserRoleRel> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(UserRoleRel::getRoleCode, "service_provider")
                .eq(UserRoleRel::getAuditStatus, "approved")
                .eq(UserRoleRel::getDelFlag, "0");
        List<UserRoleRel> rels = userRoleRelMapper.selectList(roleWrapper);
        if (rels.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> userIds = rels.stream().map(UserRoleRel::getUserId).collect(Collectors.toList());

        // 查询用户基本信息
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.in(SysUser::getUserId, userIds)
                .eq(SysUser::getStatus, "0")
                .eq(SysUser::getDelFlag, "0");
        List<SysUser> users = sysUserMapper.selectList(userWrapper);
        if (users.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询服务商扩展信息
        Map<Long, ServiceProvider> spMap = new HashMap<>();
        LambdaQueryWrapper<ServiceProvider> spWrapper = new LambdaQueryWrapper<>();
        spWrapper.in(ServiceProvider::getUserId, users.stream()
                .map(SysUser::getUserId).collect(Collectors.toList()));
        List<ServiceProvider> serviceProviders = serviceProviderMapper.selectList(spWrapper);
        for (ServiceProvider sp : serviceProviders) {
            spMap.put(sp.getUserId(), sp);
        }

        // 组装返回结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", user.getUserId());
            item.put("userName", user.getUserName());
            item.put("nickName", user.getNickName());

            ServiceProvider sp = spMap.get(user.getUserId());
            if (sp != null) {
                item.put("serviceName", sp.getServiceName());
                item.put("contactPhone", sp.getContactPhone());
                item.put("region", sp.getRegion());
            }
            result.add(item);
        }
        return result;
    }
}
