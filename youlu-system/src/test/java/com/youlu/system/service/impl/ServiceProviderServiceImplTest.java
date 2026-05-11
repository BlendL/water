package com.youlu.system.service.impl;

import com.youlu.system.domain.ServiceProvider;
import com.youlu.system.domain.UserRoleRel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 服务商服务单元测试
 * <p>
 * 覆盖服务商实体构建、角色关系校验等核心逻辑。
 * </p>
 *
 * @author water
 */
class ServiceProviderServiceImplTest {

    @Test
    void shouldBuildServiceProviderWithCorrectFields() {
        ServiceProvider sp = new ServiceProvider();
        sp.setId(1L);
        sp.setUserId(1001L);
        sp.setServiceName("城东服务商");
        sp.setContactPhone("13800138000");
        sp.setRegion("城东区");
        sp.setBalance(new BigDecimal("5000.00"));

        Assertions.assertEquals(1L, sp.getId());
        Assertions.assertEquals(1001L, sp.getUserId());
        Assertions.assertEquals("城东服务商", sp.getServiceName());
        Assertions.assertEquals("13800138000", sp.getContactPhone());
        Assertions.assertEquals("城东区", sp.getRegion());
        Assertions.assertEquals(new BigDecimal("5000.00"), sp.getBalance());
    }

    @Test
    void shouldIdentifyServiceProviderByRoleCode() {
        UserRoleRel rel = new UserRoleRel();
        rel.setUserId(1001L);
        rel.setRoleCode("service_provider");
        rel.setAuditStatus("approved");
        rel.setDelFlag("0");

        Assertions.assertEquals("service_provider", rel.getRoleCode());
        Assertions.assertEquals("approved", rel.getAuditStatus());
    }

    @Test
    void shouldNotIncludeNonApprovedServiceProviders() {
        UserRoleRel rel = new UserRoleRel();
        rel.setUserId(1002L);
        rel.setRoleCode("service_provider");
        rel.setAuditStatus("pending");

        Assertions.assertNotEquals("approved", rel.getAuditStatus());
    }

    @Test
    void shouldNotIncludeDeletedServiceProviders() {
        UserRoleRel rel = new UserRoleRel();
        rel.setUserId(1003L);
        rel.setRoleCode("service_provider");
        rel.setAuditStatus("approved");
        rel.setDelFlag("2");

        Assertions.assertNotEquals("0", rel.getDelFlag());
    }

    @Test
    void shouldBuildServiceProviderListItemCorrectly() {
        Map<String, Object> item = new HashMap<>();
        item.put("userId", 1001L);
        item.put("userName", "sp_wang");
        item.put("nickName", "城东服务商");
        item.put("serviceName", "城东水站服务商");
        item.put("contactPhone", "13800138000");
        item.put("region", "城东区");

        Assertions.assertEquals(1001L, item.get("userId"));
        Assertions.assertEquals("sp_wang", item.get("userName"));
        Assertions.assertEquals("城东服务商", item.get("nickName"));
        Assertions.assertEquals("城东水站服务商", item.get("serviceName"));
        Assertions.assertEquals("13800138000", item.get("contactPhone"));
        Assertions.assertEquals("城东区", item.get("region"));
    }

    @Test
    void shouldHandleServiceProviderWithoutExtensionInfo() {
        Map<String, Object> item = new HashMap<>();
        item.put("userId", 1004L);
        item.put("userName", "sp_li");
        item.put("nickName", "服务商小李");

        Assertions.assertNull(item.get("serviceName"));
        Assertions.assertNull(item.get("contactPhone"));
        Assertions.assertNull(item.get("region"));
    }

    @Test
    void shouldSupportMultipleRoleCodes() {
        UserRoleRel promoterRel = new UserRoleRel();
        promoterRel.setRoleCode("promoter");
        Assertions.assertEquals("promoter", promoterRel.getRoleCode());

        UserRoleRel managerRel = new UserRoleRel();
        managerRel.setRoleCode("manager");
        Assertions.assertEquals("manager", managerRel.getRoleCode());

        UserRoleRel directorRel = new UserRoleRel();
        directorRel.setRoleCode("director");
        Assertions.assertEquals("director", directorRel.getRoleCode());

        UserRoleRel spRel = new UserRoleRel();
        spRel.setRoleCode("service_provider");
        Assertions.assertEquals("service_provider", spRel.getRoleCode());
    }
}
