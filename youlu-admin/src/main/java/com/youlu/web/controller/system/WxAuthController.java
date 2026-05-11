package com.youlu.web.controller.system;

import com.youlu.common.core.domain.WxProperties;
import com.youlu.common.core.domain.model.LoginUser;
import com.youlu.common.utils.StringUtils;
import com.youlu.framework.web.service.TokenService;
import com.youlu.system.service.ConnectService;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.URIUtil;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;

@Slf4j
@Controller
@RequestMapping("/wx/auth")
public class WxAuthController {
    @Resource
    private WxMpService wxMpService;
    @Resource
    private WxProperties wxProperties;
    @Autowired
    private ConnectService connectService;
    @Autowired
    private TokenService tokenService;

    @RequestMapping("/callback")
    public String callback(Model model, String state, String code) throws WxErrorException {
        log.info("wx callback, code:{},state:{}", code, state);
        WxOAuth2AccessToken accessToken = wxMpService.getOAuth2Service().getAccessToken(code);
        String openId = accessToken.getOpenId();

        // 执行登录
        LoginUser loginUser = connectService.loadByWxOpenId(openId).getLoginUser();
        // 跳转到前端页面地址
        if (StringUtils.isNotBlank(state) && StringUtils.startsWith(state, "http")) {
            // 生成登录Token，返回给前端
            // 示例代码是通过Jwt生成Token，然后存储在Redis中
            String token = tokenService.createToken(loginUser);
            model.addAttribute("token", token);
            log.info("公众号自动登录，userId:{}，wxOpenId:{}", loginUser.getUserId(), openId);
            return "redirect:" + state + "?token=" + token;
        }

        log.info("公众号未绑定，wxOpenId:{}", openId);
        // 找不到已绑定记录，跳转到绑定页面，执行绑定
        return "redirect:" + wxProperties.getBindUrl() + "?wxOpenId=" + openId + "&state=" + state;
    }

//    @RequestMapping("/bind")
//    @ResponseBody
//    public Result<JSONObject> bind(@RequestBody WxBindVo wxBindVo) throws WxErrorException {
//        log.info("wx bind, {}", wxBindVo);
//        Result<JSONObject> result = new Result<>();
//        JSONObject obj = new JSONObject();
//        // 执行绑定，然后自动登录，等完成后跳转到原来的页面
//        LoginUser loginUser = sysUserService.checkUser(wxBindVo.getUsername(), wxBindVo.getPassword());
//        if (loginUser != null) {
//            //绑定微信OpenId
//            sysUserService.saveWxAccount(loginUser.getId(), wxBindVo.getWxOpenId());
//            //用户登录信息
//            obj.put("userInfo", loginUser);
//            obj.put("token", saveToken(loginUser));
//            result.setData(obj);
//            result.setMessage("TURE");
//            result.setCode(200);
//            log.info("微信公众号绑定后自动登录，userId:{}， wxOpenId:{}", loginUser.getUserId(), wxBindVo.getWxOpenId());
//            return result;
//        }
//        result.setData(obj);
//        result.setMessage("公众号登录失败，请联系管理员");
//        return result;
//    }

    /**
     * 微信公众号授权菜单入口
     * @param state 授权登录跳转的页面url
     */
    @RequestMapping("/index")
    public String index(String state) {
        String url = wxProperties.getCallback();
        String authorizationUrl = wxMpService.getOAuth2Service().buildAuthorizationUrl(url, WxConsts.OAuth2Scope.SNSAPI_BASE, URIUtil.encodeURIComponent(state));
        log.info("authorizationUrl = {}", authorizationUrl);
        return "redirect:" + authorizationUrl;
    }

}
