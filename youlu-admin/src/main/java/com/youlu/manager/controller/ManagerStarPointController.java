package com.youlu.manager.controller;

import com.youlu.client.dto.StarPointGrantDTO;
import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.StarPointRecord;
import com.youlu.system.service.IStarPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理后台星火值管理接口（手动发放、流水查询）
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/star-points")
public class ManagerStarPointController extends BaseController {

    @Autowired
    private IStarPointService starPointService;

    /**
     * 手动发放星火值给指定用户
     */
    @PreAuthorize("@ss.hasPermi('system:starPoints:grant')")
    @Log(title = "手动发放星火值", businessType = BusinessType.INSERT)
    @PostMapping("/grant")
    public AjaxResult grant(@RequestBody StarPointGrantDTO dto) {
        starPointService.increaseStarPoints(dto.getUserId(), dto.getAmount(), "activity",
                null, dto.getRemark() != null ? dto.getRemark() : "管理员手动发放");
        return AjaxResult.success();
    }

    /**
     * 查询星火值流水列表
     */
    @PreAuthorize("@ss.hasPermi('system:starPoints:list')")
    @GetMapping("/records")
    public TableDataInfo records(@RequestParam(required = false) Long userId,
                                 @RequestParam(required = false) String type) {
        startPage();
        List<StarPointRecord> list = starPointService.listUserRecords(userId, type);
        return getDataTable(list);
    }
}
