package com.youlu.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.system.domain.ProfitRecords;
import com.youlu.system.mapper.ProfitRecordsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理后台分润记录查询接口
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/profit")
public class ProfitReportController extends BaseController {

    @Autowired
    private ProfitRecordsMapper profitRecordsMapper;

    /**
     * 查询分润流水记录（支持按用户ID、分润类型筛选）
     *
     * @param userId 用户ID（可选）
     * @param type   分润类型（可选）: order_profit, management_bonus, merchant_binding_bonus
     */
    @PreAuthorize("@ss.hasPermi('system:profit:list')")
    @GetMapping("/records")
    public TableDataInfo records(@RequestParam(required = false) Long userId,
                                 @RequestParam(required = false) String type) {
        startPage();
        LambdaQueryWrapper<ProfitRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProfitRecords::getDelFlag, "0");
        if (userId != null) {
            wrapper.eq(ProfitRecords::getUserId, userId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(ProfitRecords::getType, type);
        }
        wrapper.orderByDesc(ProfitRecords::getCreateTime);
        List<ProfitRecords> list = profitRecordsMapper.selectList(wrapper);
        return getDataTable(list);
    }
}
