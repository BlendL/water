package com.youlu.client.controller;

import com.youlu.client.dto.StarPointTransferDTO;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.StarPointRecord;
import com.youlu.system.service.IStarPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端星火值接口（余额查询、转赠、流水）
 *
 * @author water
 */
@RestController
@RequestMapping("/client/star-points")
public class ClientStarPointController extends BaseController {

    @Autowired
    private IStarPointService starPointService;

    /**
     * 查询星火值余额
     */
    @GetMapping("/balance")
    public AjaxResult getBalance() {
        Long userId = SecurityUtils.getUserId();
        Long balance = starPointService.getUserStarPoints(userId);
        return AjaxResult.success(balance);
    }

    /**
     * 转赠星火值给其他用户
     */
    @PostMapping("/transfer")
    public AjaxResult transfer(@RequestBody StarPointTransferDTO dto) {
        Long fromUserId = SecurityUtils.getUserId();
        starPointService.transferStarPoints(fromUserId, dto.getToUserId(), dto.getAmount());
        return AjaxResult.success();
    }

    /**
     * 查询星火值流水列表
     */
    @GetMapping("/records")
    public TableDataInfo records(@RequestParam(required = false) String type) {
        Long userId = SecurityUtils.getUserId();
        List<StarPointRecord> list = starPointService.listUserRecords(userId, type);
        return getDataTable(list);
    }
}
