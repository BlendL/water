package com.youlu.client.controller;

import com.youlu.client.dto.UserAddressRequest;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.UserAddress;
import com.youlu.system.domain.vo.UserAddressParam;
import com.youlu.system.service.IUserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端地址接口
 *
 * @author water
 */
@RestController
@RequestMapping("/client/addresses")
public class ClientAddressController extends BaseController {

    @Autowired
    private IUserAddressService userAddressService;

    @GetMapping
    public TableDataInfo list() {
        startPage();
        List<UserAddress> list = userAddressService.selectUserAddressList(SecurityUtils.getUserId());
        return getDataTable(list);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id) {
        return AjaxResult.success(userAddressService.selectUserAddressDetail(SecurityUtils.getUserId(), id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody UserAddressRequest request) {
        return AjaxResult.success(userAddressService.addAddress(SecurityUtils.getUserId(), getUsername(), toParam(request)));
    }

    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody UserAddressRequest request) {
        userAddressService.updateAddress(SecurityUtils.getUserId(), getUsername(), id, toParam(request));
        return AjaxResult.success();
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        userAddressService.deleteAddress(SecurityUtils.getUserId(), getUsername(), id);
        return AjaxResult.success();
    }

    private UserAddressParam toParam(UserAddressRequest request) {
        UserAddressParam param = new UserAddressParam();
        param.setReceiverName(request.getReceiverName());
        param.setReceiverPhone(request.getReceiverPhone());
        param.setProvince(request.getProvince());
        param.setCity(request.getCity());
        param.setDistrict(request.getDistrict());
        param.setDetailAddress(request.getDetailAddress());
        param.setIsDefault(request.getIsDefault());
        return param;
    }
}
