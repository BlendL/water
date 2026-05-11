package com.youlu.web.controller.system;


import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.common.utils.poi.ExcelUtil;
import com.youlu.system.domain.SysEmergencyContact;
import com.youlu.system.service.ISysEmergencyContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 紧急联系人Controller
 * 
 * @author ruoyi
 * @date 2024-10-25
 */
@RestController
@RequestMapping("/system/contact")
public class SysEmergencyContactController extends BaseController
{
    @Autowired
    private ISysEmergencyContactService sysEmergencyContactService;

    /**
     * 查询紧急联系人列表
     */
//    @PreAuthorize("@ss.hasPermi('system:contact:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysEmergencyContact sysEmergencyContact)
    {
        Long userId = SecurityUtils.getUserId();
        if (userId==null) {
            return null;
        }
        sysEmergencyContact.setUserId(String.valueOf(userId));
        startPage();
        List<SysEmergencyContact> list = sysEmergencyContactService.selectSysEmergencyContactList(sysEmergencyContact);
        return getDataTable(list);
    }

    /**
     * 导出紧急联系人列表
     */

    @PostMapping("/export")
    public void export(HttpServletResponse response, SysEmergencyContact sysEmergencyContact)
    {
        List<SysEmergencyContact> list = sysEmergencyContactService.selectSysEmergencyContactList(sysEmergencyContact);
        ExcelUtil<SysEmergencyContact> util = new ExcelUtil<SysEmergencyContact>(SysEmergencyContact.class);
        util.exportExcel(response, list, "紧急联系人数据");
    }

    /**
     * 获取紧急联系人详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(sysEmergencyContactService.selectSysEmergencyContactById(id));
    }

    /**
     * 新增紧急联系人
     */
    @PostMapping
    public AjaxResult add(@RequestBody SysEmergencyContact sysEmergencyContact)
    {
        Long userId = SecurityUtils.getUserId();
        if (userId==null) {
            return AjaxResult.error("此账号非法");
        }
        sysEmergencyContact.setUserId(String.valueOf(userId));
        return toAjax(sysEmergencyContactService.insertSysEmergencyContact(sysEmergencyContact));
    }

    /**
     * 修改紧急联系人
     */
    @PutMapping
    public AjaxResult edit(@RequestBody SysEmergencyContact sysEmergencyContact)
    {
        return toAjax(sysEmergencyContactService.updateSysEmergencyContact(sysEmergencyContact));
    }

    /**
     * 删除紧急联系人
     */
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(sysEmergencyContactService.deleteSysEmergencyContactByIds(ids));
    }

    /**
     * 打电话空接口
     */

    @GetMapping("callPhone")
    public AjaxResult callPhone()
    {
        return toAjax(true);
    }

}
