package com.youlu.system.service;

import com.youlu.system.domain.UserAddress;
import com.youlu.system.domain.vo.UserAddressParam;

import java.util.List;

/**
 * 用户地址服务接口
 *
 * @author water
 */
public interface IUserAddressService {

    Long addAddress(Long userId, String username, UserAddressParam param);

    void updateAddress(Long userId, String username, Long id, UserAddressParam param);

    void deleteAddress(Long userId, String username, Long id);

    List<UserAddress> selectUserAddressList(Long userId);

    UserAddress selectUserAddressDetail(Long userId, Long id);
}
