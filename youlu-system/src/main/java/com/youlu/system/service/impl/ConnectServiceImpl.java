package com.youlu.system.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.core.domain.WechatMPLoginParams;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.domain.entity.Token;
import com.youlu.common.core.domain.model.LoginUser;
import com.youlu.common.core.domain.model.connection.AuthToken;
import com.youlu.common.core.domain.model.connection.Connect;
import com.youlu.common.core.domain.model.connection.ConnectAuthUser;
import com.youlu.common.core.redis.RedisCache;
import com.youlu.common.enums.connection.ClientTypeEnum;
import com.youlu.common.enums.connection.ConnectEnum;
import com.youlu.common.enums.connection.SourceEnum;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.payment.kit.dto.ConnectQueryDTO;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.common.utils.http.HttpUtils;
import com.youlu.common.utils.uuid.UuidUtils;
import com.youlu.system.domain.SysUserRole;
import com.youlu.system.mapper.ConnectMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.mapper.SysUserRoleMapper;
import com.youlu.system.service.ConnectService;
import com.youlu.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.naming.NoPermissionException;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.Security;
import java.util.*;

/**
 * 联合登陆接口实现
 *
 * @author Chopper
 */
@Slf4j
@Service
public class ConnectServiceImpl extends ServiceImpl<ConnectMapper, Connect> implements ConnectService {

    static final boolean AUTO_REGION = true;
    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ConnectMapper connectMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private RedisCache redisCache;


    @Override
    public Token miniProgramAutoLogin(WechatMPLoginParams params) {
        Map<String, String> map = new HashMap<>(3);
        //得到微信小程序联合登陆信息
        JSONObject json = this.getConnect(params.getCode());
        //存储session key 后续登录用得到
        String sessionKey = json.getStr("session_key");
        String unionId = json.getStr("unionid");
        String openId = json.getStr("openid");
        map.put("sessionKey", sessionKey);
        map.put("unionId", unionId);
        map.put("openId", openId);

        //微信联合登陆参数
        return phoneMpBindAndLogin(map.get("sessionKey"), params, map.get("openId"), map.get("unionId"));
    }

    @Override
    public Token loadByWxOpenId(String openId) {
        try {
            ConnectAuthUser connectAuthUser = new ConnectAuthUser();
            connectAuthUser.setUuid(openId);
            connectAuthUser.setNickname("微信用户");
            connectAuthUser.setAvatar("");
            connectAuthUser.setUsername(UuidUtils.getUUID());
            connectAuthUser.setSource(ConnectEnum.WECHAT);
            connectAuthUser.setType(ClientTypeEnum.WECHAT_MP);

            AuthToken authToken = new AuthToken();
            authToken.setUnionId("");
            connectAuthUser.setToken(authToken);
            return this.unionLoginCallback(connectAuthUser, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    @Override
    public Connect queryConnect(ConnectQueryDTO connectQueryDTO) {

        LambdaQueryWrapper<Connect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CharSequenceUtil.isNotEmpty(connectQueryDTO.getUserId()), Connect::getUserId,
                        connectQueryDTO.getUserId())
                .eq(CharSequenceUtil.isNotEmpty(connectQueryDTO.getUnionType()), Connect::getUnionType,
                        connectQueryDTO.getUnionType())
                .eq(CharSequenceUtil.isNotEmpty(connectQueryDTO.getUnionId()), Connect::getUnionId,
                        connectQueryDTO.getUnionId());
        return this.getOne(queryWrapper, false);
    }


    /**
     * 通过微信返回等code 获取openid 等信息
     *
     * @param code 微信code
     * @return 微信返回的信息
     */
    public JSONObject getConnect(String code) {
        String url = "https://api.weixin.qq.com/sns/jscode2session?" +
                "appid=" + "wx0a012a024cdee163" + "&" +
                "secret=" + "957421ec35fd6f0f07239bc20d4c44b7" + "&" +
                "js_code=" + code + "&" +
                "grant_type=authorization_code";
        String content = HttpUtils.doGet(url, "UTF-8", 100, 1000);
        log.error(content);
        return JSONUtil.parseObj(content);
    }

    /**
     * 手机号 绑定 且 自动登录
     *
     * @param sessionKey 微信sessionKey
     * @param params     微信小程序自动登录参数
     * @param openId     微信openid
     * @param unionId    微信unionid
     * @return token
     */
    @Transactional(rollbackFor = Exception.class)
    public Token phoneMpBindAndLogin(String sessionKey, WechatMPLoginParams params, String openId, String unionId) {
        try {
            String encryptedData = params.getEncryptedData().replace(" ", "+");
            String iv = params.getIv();
            JSONObject userInfo = this.getUserInfo(encryptedData, sessionKey, iv);
            log.info("联合登陆返回：{}", userInfo.toString());

            ConnectAuthUser connectAuthUser = new ConnectAuthUser();
            connectAuthUser.setUuid(openId);
            connectAuthUser.setNickname(params.getNickName());
            connectAuthUser.setAvatar(params.getImage());

            if (userInfo.containsKey("purePhoneNumber")) {
                String phone = (String) userInfo.get("purePhoneNumber");
                connectAuthUser.setUsername("m" + phone);
                connectAuthUser.setPhone(phone);
            } else {
                connectAuthUser.setUsername(UuidUtils.getUUID());
            }
            connectAuthUser.setSource(ConnectEnum.WECHAT);
            connectAuthUser.setType(ClientTypeEnum.WECHAT_MP);

            AuthToken authToken = new AuthToken();
            authToken.setUnionId(unionId);
            connectAuthUser.setToken(authToken);
            connectAuthUser.setInviteCode(params.getInviteCode());
            log.info("connectAuthUser============" + JSONUtil.toJsonStr(params));
            return this.unionLoginCallback(connectAuthUser, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 第三方联合登陆
     * 1.判断是否使用开放平台
     * 1.1如果使用开放平台则使用UnionId进行登录
     * 1.2如果不适用开放平台则使用OpenId进行登录
     * <p>
     * 2.用户登录后判断绑定OpenId
     *
     * @param authUser 第三方登录封装类
     * @param longTerm 是否长时间有效
     * @return token
     * @throws NoPermissionException 不允许操作
     */
    private Token unionLoginCallback(ConnectAuthUser authUser, boolean longTerm) {
        long l = 0;
        LoginUser loginUser=new LoginUser();

        try {
            SysUser member = null;
            //判断是否传递手机号，如果传递手机号则使用手机号登录
            if (StrUtil.isNotBlank(authUser.getPhone())) {
                LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(SysUser::getPhonenumber, authUser.getPhone())
                        .eq(SysUser::getDelFlag, 0);
                member = userMapper.selectOne(wrapper);
            }
            //如果未查到手机号的会员则使用第三方登录
            if (member == null) {
                LambdaQueryWrapper<Connect> queryWrapper = new LambdaQueryWrapper<Connect>();
                //使用UnionId登录
                if (authUser.getToken() != null && StrUtil.isNotBlank(authUser.getToken().getUnionId())) {
                    queryWrapper.eq(Connect::getUnionId, authUser.getToken().getUnionId())
                            .eq(Connect::getUnionType, authUser.getSource());
                } else {
                    //使用OpenID登录
                    SourceEnum sourceEnum = SourceEnum.getSourceEnum(authUser.getSource(), authUser.getType());
                    queryWrapper.eq(Connect::getUnionId, authUser.getUuid())
                            .eq(Connect::getUnionType, sourceEnum.name());
                }

                //查询绑定关系
                Connect connect = this.getOne(queryWrapper);

                if (connect == null) {
                    loginUser = creatConnectAndSysUser(authUser);
                } else {
                    //查询会员
                    log.info("有connect+++++++++++");
//                    member = memberService.getById(connect.getUserId());
//                    member = userMapper.selectUserById(Long.parseLong(connect.getUserId()));
                    member = userMapper.selectUserById(Long.parseLong(connect.getUserId()));
                    //如果未绑定会员，则把刚才查询到的联合登录表数据删除
                    if (member == null) {
                        log.info("没有查出member+++++++++++");
                        connectMapper.deleteById(Long.parseLong(connect.getUserId()));
                        loginUser = creatConnectAndSysUser(authUser);
                    }else {
                        loginUser.setUserId(member.getUserId());
                        SysUser sysUser = new SysUser();
                        sysUser.setUserId(member.getUserId());
                        sysUser.setRoleId(100L);
                        sysUser.setPassword(SecurityUtils.encryptPassword("123456"));
                        sysUser.setNickName(member.getNickName());
                        sysUser.setUserName(String.valueOf(member.getUserId()));
                        loginUser.setUser(sysUser);
                    }
                }
            }

        } catch (Exception e) {
            log.error("联合登陆失败：", e);
            throw e;
        }

        Token token = new Token();
        token.setRefreshToken(String.valueOf(l));
        token.setLoginUser(loginUser);
        return token;
    }

    /**
     * 创建
     * @param authUser
     * @return
     */
    private LoginUser creatConnectAndSysUser(ConnectAuthUser authUser) {
        //新增联合登录的表用户信息
        long uuid = UuidUtils.generateNumericUUID();
        log.info("没有connect========");
//                    member = userMapper.autoRegister(authUser);
        Connect newConnect = new Connect();
        newConnect.setId(uuid);
        newConnect.setUnionId(authUser.getUuid());
        newConnect.setUnionType(authUser.getType().value());
        newConnect.setUserId(String.valueOf(uuid));
        newConnect.setCreateTime(new Date());
        connectMapper.insert(newConnect);
        //新增用户信息
        SysUser sysUser = new SysUser();
        sysUser.setUserId(uuid);
        sysUser.setUserName(String.valueOf(uuid));
        sysUser.setNickName(authUser.getNickname());
        sysUser.setRoleId(100L);
        sysUser.setPassword(SecurityUtils.encryptPassword("123456"));
        sysUser.setRemark("微信用户");
        userMapper.insertUser(sysUser);
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(uuid);
        sysUserRole.setRoleId(100L);
        userRoleMapper.insert(sysUserRole);
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(uuid);
        loginUser.setUser(sysUser);

//        redisCache.setCacheObject("login_tokens:" + String.valueOf(uuid), loginUser);
        return loginUser;
    }


    /**
     * 解密，获取微信信息
     *
     * @param encryptedData 加密信息
     * @param sessionKey    微信sessionKey
     * @param iv            微信揭秘参数
     * @return 用户信息
     */
    public JSONObject getUserInfo(String encryptedData, String sessionKey, String iv) {

        log.info("encryptedData:{},sessionKey:{},iv:{}", encryptedData, sessionKey, iv);
        //被加密的数据
        byte[] dataByte = Base64.getDecoder().decode(encryptedData);
        //加密秘钥
        byte[] keyByte = Base64.getDecoder().decode(sessionKey);
        //偏移量
        byte[] ivByte = Base64.getDecoder().decode(iv);
        try {
            //如果密钥不足16位，那么就补足.  这个if 中的内容很重要
            int base = 16;
            if (keyByte.length % base != 0) {
                int groups = keyByte.length / base + (keyByte.length % base != 0 ? 1 : 0);
                byte[] temp = new byte[groups * base];
                Arrays.fill(temp, (byte) 0);
                System.arraycopy(keyByte, 0, temp, 0, keyByte.length);
                keyByte = temp;
            }
            //初始化
            Security.addProvider(new BouncyCastleProvider());
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");
            SecretKeySpec spec = new SecretKeySpec(keyByte, "AES");
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("AES");
            parameters.init(new IvParameterSpec(ivByte));
            //初始化
            cipher.init(Cipher.DECRYPT_MODE, spec, parameters);
            byte[] resultByte = cipher.doFinal(dataByte);
            if (null != resultByte && resultByte.length > 0) {
                String result = new String(resultByte, StandardCharsets.UTF_8);
                return JSONUtil.parseObj(result);
            }
        } catch (Exception e) {
            log.error("解密，获取微信信息错误", e);
        }
        throw new ServiceException("联合第三方登录，授权信息错误");
    }


}