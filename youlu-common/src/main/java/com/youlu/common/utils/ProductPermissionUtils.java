package com.youlu.common.utils;

import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.domain.model.LoginUser;
import com.youlu.common.enums.MallTypeEnum;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 商品权限工具类
 *
 * @author water
 */
@Component
public class ProductPermissionUtils {

    public boolean canViewMall(String mallType) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return false;
        }
        MallTypeEnum mallTypeEnum = MallTypeEnum.fromCode(mallType);
        if (mallTypeEnum == null) {
            return false;
        }
        List<String> roles = getRoleCodes(loginUser);
        switch (mallTypeEnum) {
            case EXCHANGE:
            case PLATFORM:
                return true;
            case MEMBER:
                return isVip(loginUser) || roles.contains("promoter") || roles.contains("manager") || roles.contains("director");
            case PURCHASE:
                return roles.contains("merchant");
            case TEAM:
                return roles.contains("promoter") || roles.contains("manager") || roles.contains("director");
            default:
                return false;
        }
    }

    public boolean canUpload(String mallType) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return false;
        }
        MallTypeEnum mallTypeEnum = MallTypeEnum.fromCode(mallType);
        if (mallTypeEnum == null) {
            return false;
        }
        List<String> roles = getRoleCodes(loginUser);
        switch (mallTypeEnum) {
            case EXCHANGE:
                return roles.contains("admin") || roles.contains("merchant");
            case PLATFORM:
                return roles.contains("admin");
            case MEMBER:
                return isVip(loginUser) || roles.contains("promoter") || roles.contains("manager")
                        || roles.contains("director") || roles.contains("admin");
            case PURCHASE:
                return roles.contains("merchant") || roles.contains("admin");
            case TEAM:
                return roles.contains("promoter") || roles.contains("manager") || roles.contains("director")
                        || roles.contains("admin");
            default:
                return false;
        }
    }

    public boolean isAdmin() {
        return SecurityUtils.isAdmin(SecurityUtils.getUserId()) || SecurityUtils.hasRole("admin");
    }

    public boolean canManageOwnProduct(Long ownerUserId) {
        if (ownerUserId == null) {
            return false;
        }
        if (isAdmin()) {
            return true;
        }
        return ownerUserId.equals(SecurityUtils.getUserId());
    }

    public boolean requiresAudit(String mallType) {
        MallTypeEnum mallTypeEnum = MallTypeEnum.fromCode(mallType);
        return mallTypeEnum != null && mallTypeEnum.isAuditRequired();
    }

    public boolean isExchangeMall(String mallType) {
        MallTypeEnum mallTypeEnum = MallTypeEnum.fromCode(mallType);
        return mallTypeEnum != null && mallTypeEnum.isExchangeMall();
    }

    private boolean isVip(LoginUser loginUser) {
        SysUser user = loginUser.getUser();
        return user != null && Integer.valueOf(1).equals(user.getIsVip());
    }

    private List<String> getRoleCodes(LoginUser loginUser) {
        if (loginUser.getUser() == null || loginUser.getUser().getRoleCodes() == null) {
            return Collections.emptyList();
        }
        return loginUser.getUser().getRoleCodes();
    }
}
