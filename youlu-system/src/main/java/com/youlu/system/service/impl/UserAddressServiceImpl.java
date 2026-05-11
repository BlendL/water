package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.StringUtils;
import com.youlu.system.domain.UserAddress;
import com.youlu.system.domain.vo.UserAddressParam;
import com.youlu.system.mapper.UserAddressMapper;
import com.youlu.system.service.IUserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 用户地址服务实现
 *
 * @author water
 */
@Service
public class UserAddressServiceImpl implements IUserAddressService {

    private static final String DEL_FLAG_NORMAL = "0";
    private static final String DEL_FLAG_DELETED = "2";

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addAddress(Long userId, String username, UserAddressParam param) {
        validateParam(param);
        long count = userAddressMapper.selectCount(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getDelFlag, DEL_FLAG_NORMAL));
        if (count >= 20) {
            throw new ServiceException("最多只能保存20个地址");
        }
        Date now = new Date();
        if (Integer.valueOf(1).equals(param.getIsDefault())) {
            clearDefault(userId, username, now);
        }
        UserAddress address = new UserAddress();
        address.setUserId(userId);
        address.setReceiverName(param.getReceiverName());
        address.setReceiverPhone(param.getReceiverPhone());
        address.setProvince(param.getProvince());
        address.setCity(param.getCity());
        address.setDistrict(param.getDistrict());
        address.setDetailAddress(param.getDetailAddress());
        address.setIsDefault(Integer.valueOf(1).equals(param.getIsDefault()) ? 1 : 0);
        address.setCreateBy(username);
        address.setCreateTime(now);
        address.setUpdateBy(username);
        address.setUpdateTime(now);
        address.setDelFlag(DEL_FLAG_NORMAL);
        userAddressMapper.insert(address);
        return address.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, String username, Long id, UserAddressParam param) {
        validateParam(param);
        UserAddress address = getOwnAddress(userId, id);
        Date now = new Date();
        if (Integer.valueOf(1).equals(param.getIsDefault())) {
            clearDefault(userId, username, now);
        }
        address.setReceiverName(param.getReceiverName());
        address.setReceiverPhone(param.getReceiverPhone());
        address.setProvince(param.getProvince());
        address.setCity(param.getCity());
        address.setDistrict(param.getDistrict());
        address.setDetailAddress(param.getDetailAddress());
        address.setIsDefault(Integer.valueOf(1).equals(param.getIsDefault()) ? 1 : 0);
        address.setUpdateBy(username);
        address.setUpdateTime(now);
        userAddressMapper.updateById(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, String username, Long id) {
        UserAddress address = getOwnAddress(userId, id);
        address.setDelFlag(DEL_FLAG_DELETED);
        address.setIsDefault(0);
        address.setUpdateBy(username);
        address.setUpdateTime(new Date());
        userAddressMapper.updateById(address);
    }

    @Override
    public List<UserAddress> selectUserAddressList(Long userId) {
        return userAddressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getDelFlag, DEL_FLAG_NORMAL)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getUpdateTime));
    }

    @Override
    public UserAddress selectUserAddressDetail(Long userId, Long id) {
        return getOwnAddress(userId, id);
    }

    private void validateParam(UserAddressParam param) {
        if (param == null) {
            throw new ServiceException("地址参数不能为空");
        }
        if (StringUtils.isEmpty(param.getReceiverName()) || StringUtils.isEmpty(param.getReceiverPhone())
                || StringUtils.isEmpty(param.getDetailAddress())) {
            throw new ServiceException("收件人、手机号、详细地址不能为空");
        }
    }

    private UserAddress getOwnAddress(Long userId, Long id) {
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null || !userId.equals(address.getUserId()) || !DEL_FLAG_NORMAL.equals(address.getDelFlag())) {
            throw new ServiceException("地址不存在");
        }
        return address;
    }

    private void clearDefault(Long userId, String username, Date now) {
        List<UserAddress> addressList = userAddressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getDelFlag, DEL_FLAG_NORMAL)
                .eq(UserAddress::getIsDefault, 1));
        for (UserAddress address : addressList) {
            address.setIsDefault(0);
            address.setUpdateBy(username);
            address.setUpdateTime(now);
            userAddressMapper.updateById(address);
        }
    }
}
