package com.youlu.system.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlu.common.core.domain.entity.SysDictType;
import com.youlu.system.domain.SysEmergencyContact;

import java.util.List;

/**
 * 紧急联系人Mapper接口
 *
 * @author ruoyi
 * @date 2024-10-29
 */
public interface SysEmergencyContactMapper extends BaseMapper<SysEmergencyContact> {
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
     * 删除紧急联系人
     *
     * @param id 紧急联系人主键
     * @return 结果
     */
    public int deleteSysEmergencyContactById(String id);

    /**
     * 批量删除紧急联系人
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysEmergencyContactByIds(String[] ids);
}
