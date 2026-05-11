package com.youlu.common.utils;

import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.domain.model.LoginUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Collections;

class ProductPermissionUtilsTest {

    private final ProductPermissionUtils productPermissionUtils = new ProductPermissionUtils();

    @Test
    void shouldAllowMemberMallForVip() {
        mockLoginUser(100L, "vip", 1, "vip");
        Assertions.assertTrue(productPermissionUtils.canViewMall("member"));
    }

    @Test
    void shouldAllowMemberMallForVipWithoutRoleCode() {
        mockLoginUser(105L, "vip_user", 1);
        Assertions.assertTrue(productPermissionUtils.canViewMall("member"));
        Assertions.assertTrue(productPermissionUtils.canUpload("member"));
    }

    @Test
    void shouldDenyPurchaseMallForVip() {
        mockLoginUser(101L, "vip", 1, "vip");
        Assertions.assertFalse(productPermissionUtils.canViewMall("purchase"));
    }

    @Test
    void shouldAllowPurchaseMallForMerchant() {
        mockLoginUser(102L, "merchant", 0, "merchant");
        Assertions.assertTrue(productPermissionUtils.canViewMall("purchase"));
        Assertions.assertTrue(productPermissionUtils.canUpload("purchase"));
    }

    @Test
    void shouldAllowTeamMallForPromoter() {
        mockLoginUser(103L, "promoter", 0, "promoter");
        Assertions.assertTrue(productPermissionUtils.canViewMall("team"));
        Assertions.assertTrue(productPermissionUtils.canUpload("team"));
    }

    @Test
    void shouldOnlyAllowPlatformUploadForAdmin() {
        mockLoginUser(1L, "admin", 0, "admin");
        Assertions.assertTrue(productPermissionUtils.canUpload("platform"));
        mockLoginUser(104L, "merchant", 0, "merchant");
        Assertions.assertFalse(productPermissionUtils.canUpload("platform"));
    }

    @Test
    void shouldHandleInvalidMallTypeAndNullLogin() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
        Assertions.assertFalse(productPermissionUtils.canViewMall("member"));
        Assertions.assertFalse(productPermissionUtils.canUpload("unknown"));
    }

    private void mockLoginUser(Long userId, String userName, Integer isVip, String... roleCodes) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setUserName(userName);
        user.setIsVip(isVip);
        user.setRoleCodes(roleCodes == null ? Collections.emptyList() : Arrays.asList(roleCodes));
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(userId);
        loginUser.setUser(user);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, null);
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }
}
