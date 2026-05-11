package com.youlu.client.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.client.dto.WithdrawApplyDTO;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.ProfitRecords;
import com.youlu.system.domain.WithdrawRequests;
import com.youlu.system.mapper.ProfitRecordsMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.system.service.IWithdrawService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户端余额管理接口（余额查询、提现申请、提现记录、分润流水）
 *
 * @author water
 */
@RestController
@RequestMapping("/client/balance")
public class ClientBalanceController extends BaseController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private IWithdrawService withdrawService;

    @Autowired
    private ProfitRecordsMapper profitRecordsMapper;

    /**
     * 查询人民币余额
     */
    @GetMapping("/info")
    public AjaxResult getBalance() {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null) {
            return error("用户不存在");
        }
        return AjaxResult.success(user.getBalance());
    }

    /**
     * 申请提现
     *
     * @param dto 提现申请参数（金额、银行卡信息）
     */
    @PostMapping("/withdraw/apply")
    public AjaxResult applyWithdraw(@Valid @RequestBody WithdrawApplyDTO dto) {
        Long userId = SecurityUtils.getUserId();
        withdrawService.applyWithdraw(userId, dto.getAmount(),
                dto.getBankAccount(), dto.getBankName(), dto.getAccountName());
        return AjaxResult.success();
    }

    /**
     * 查询我的提现记录
     */
    @GetMapping("/withdraw/records")
    public TableDataInfo withdrawRecords() {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<WithdrawRequests> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawRequests::getUserId, userId)
                .eq(WithdrawRequests::getDelFlag, "0")
                .orderByDesc(WithdrawRequests::getCreateTime);
        List<WithdrawRequests> list = withdrawService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 查询我的分润流水
     */
    @GetMapping("/profit/records")
    public TableDataInfo profitRecords() {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<ProfitRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProfitRecords::getUserId, userId)
                .eq(ProfitRecords::getDelFlag, "0")
                .orderByDesc(ProfitRecords::getCreateTime);
        List<ProfitRecords> list = profitRecordsMapper.selectList(wrapper);
        return getDataTable(list);
    }
}
