package com.youlu.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.LotteryProducts;
import com.youlu.system.service.ILotteryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 管理后台奖品管理接口（CRUD）
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/lottery/products")
public class ManagerLotteryProductController extends BaseController {

    @Autowired
    private ILotteryService lotteryService;

    /**
     * 奖品列表
     */
    @PreAuthorize("@ss.hasPermi('system:lottery:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String name,
                              @RequestParam(required = false) String status) {
        startPage();
        LambdaQueryWrapper<LotteryProducts> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(LotteryProducts::getName, name);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(LotteryProducts::getStatus, status);
        }
        wrapper.eq(LotteryProducts::getDelFlag, "0");
        wrapper.orderByDesc(LotteryProducts::getCreateTime);
        List<LotteryProducts> list = lotteryService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 新增奖品
     */
    @PreAuthorize("@ss.hasPermi('system:lottery:add')")
    @Log(title = "新增奖品", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody LotteryProducts product) {
        Date now = new Date();
        String username = SecurityUtils.getUsername();
        product.setCreateBy(username);
        product.setCreateTime(now);
        product.setUpdateBy(username);
        product.setUpdateTime(now);
        product.setDelFlag("0");
        if (product.getStatus() == null) {
            product.setStatus("1");
        }
        lotteryService.save(product);
        return AjaxResult.success();
    }

    /**
     * 修改奖品
     */
    @PreAuthorize("@ss.hasPermi('system:lottery:edit')")
    @Log(title = "修改奖品", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody LotteryProducts product) {
        product.setUpdateBy(SecurityUtils.getUsername());
        product.setUpdateTime(new Date());
        lotteryService.updateById(product);
        return AjaxResult.success();
    }

    /**
     * 删除奖品（逻辑删除）
     */
    @PreAuthorize("@ss.hasPermi('system:lottery:remove')")
    @Log(title = "删除奖品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            LotteryProducts product = lotteryService.getById(id);
            if (product != null) {
                product.setDelFlag("2");
                product.setUpdateBy(SecurityUtils.getUsername());
                product.setUpdateTime(new Date());
                lotteryService.updateById(product);
            }
        }
        return AjaxResult.success();
    }
}
