package com.youlu.system.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.common.core.domain.WechatMPLoginParams;
import com.youlu.common.core.domain.entity.Token;
import com.youlu.common.core.domain.model.connection.Connect;
import com.youlu.common.payment.kit.dto.ConnectQueryDTO;

/**
 * 联合登陆接口
 *
 * @author Chopper
 */
public interface ConnectService extends IService<Connect> {

    /**
     * 微信一键登录
     * 小程序自动登录 没有账户自动注册
     *
     * @param params 微信小程序登录参数
     * @return token
     */
    Token miniProgramAutoLogin(WechatMPLoginParams params);

    /**
     * 使用openid进行查询
     * 查询不到重新绑定关系
     * @param openId
     * @return
     */
    Token loadByWxOpenId(String openId);


    /**
     * 根据查询dto获取查询对象
     *
     * @param connectQueryDTO
     * @return
     */
    Connect queryConnect(ConnectQueryDTO connectQueryDTO);
}