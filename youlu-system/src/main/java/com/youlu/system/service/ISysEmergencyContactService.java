package com.youlu.system.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.common.core.domain.model.connection.Connect;
import com.youlu.system.domain.SysEmergencyContact;

import java.util.List;

/**
 * 紧急联系人Service接口
 *
 * @author ruoyi
 * @date 2024-10-29
 */
public interface ISysEmergencyContactService extends IService<SysEmergencyContact> {
    /**
     * 查询紧急联系人
     *
     * @param id 紧急联系人主键
     * @return 紧急联系人
     */
    public SysEmergencyContact selectSysEmergencyContactById(String id);

    /**
     * 查询紧急联系人列表
     *
     * @param sysEmergencyContact 紧急联系人
     * @return 紧急联系人集合
     */
    public List<SysEmergencyContact> selectSysEmergencyContactList(SysEmergencyContact sysEmergencyContact);

    /**
     * 新增紧急联系人
     *
     * @param sysEmergencyContact 紧急联系人
     * @return 结果
     */
    public int insertSysEmergencyContact(SysEmergencyContact sysEmergencyContact);

    /**
     * 修改紧急联系人
     *
     * @param sysEmergencyContact 紧急联系人
     * @return 结果
     */
    public int updateSysEmergencyContact(SysEmergencyContact sysEmergencyContact);

    /**
     * 批量删除紧急联系人
     *
     * @param ids 需要删除的紧急联系人主键集合
     * @return 结果
     */
    public int deleteSysEmergencyContactByIds(String[] ids);

    /**
     * 删除紧急联系人信息
     *
     * @param id 紧急联系人主键
     * @return 结果
     */
    public int deleteSysEmergencyContactById(String id);
}
