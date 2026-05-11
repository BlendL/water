package com.youlu.web.controller.system;

import java.util.List;
import java.util.Set;

import com.youlu.common.core.domain.WechatMPLoginParams;
import com.youlu.common.core.domain.entity.Token;
import com.youlu.common.enums.LoginType;
import com.youlu.common.utils.StringUtils;
import com.youlu.framework.web.service.TokenService;
import com.youlu.system.service.ConnectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.youlu.common.constant.Constants;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.domain.entity.SysMenu;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.domain.model.LoginBody;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.framework.web.service.SysLoginService;
import com.youlu.framework.web.service.SysPermissionService;
import com.youlu.system.service.ISysMenuService;

/**
 * 登录验证
 *
 * @author ruoyi
 */
@RestController
public class SysLoginController {

    @Autowired
    public ConnectService connectService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    /**
     * 登录方法
     * 账号密码登录
     * 微信登录
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody) {
        AjaxResult ajax = AjaxResult.success();
        String token = "";
        //如果没有登录类型默认使用PC的
        if (loginBody.getLoginType() == null || loginBody.getLoginType() == LoginType.PC) {
            // 生成令牌
          token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                    loginBody.getUuid());

        } else if (loginBody.getLoginType() == LoginType.APPLET) {
            Token token1 = this.connectService.miniProgramAutoLogin(loginBody.getParams());
            token = tokenService.createToken(token1.getLoginUser());
        }
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo() {
        SysUser user = SecurityUtils.getLoginUser().getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        return ajax;
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters() {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return AjaxResult.success(menuService.buildMenus(menus));
    }
}
