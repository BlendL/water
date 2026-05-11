package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.utils.DateUtils;
import com.youlu.common.utils.uuid.UuidUtils;
import com.youlu.system.domain.SysConfig;
import com.youlu.system.domain.SysEmergencyContact;
import com.youlu.system.mapper.SysConfigMapper;
import com.youlu.system.mapper.SysEmergencyContactMapper;
import com.youlu.system.service.ISysEmergencyContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 紧急联系人Service业务层处理
 * 
 * @author ruoyi
 * @date 2024-10-29
 */
@Service
public class SysEmergencyContactServiceImpl  extends ServiceImpl<SysEmergencyContactMapper, SysEmergencyContact>  implements ISysEmergencyContactService
{
    @Autowired
    private SysEmergencyContactMapper sysEmergencyContactMapper;

    /**
     * 查询紧急联系人
     * 
     * @param id 紧急联系人主键
     * @return 紧急联系人
     */
    @Override
    public SysEmergencyContact selectSysEmergencyContactById(String id)
    {
        return sysEmergencyContactMapper.selectSysEmergencyContactById(id);
    }

    /**
     * 查询紧急联系人列表
     * 
     * @param sysEmergencyContact 紧急联系人
     * @return 紧急联系人
     */
    @Override
    public List<SysEmergencyContact> selectSysEmergencyContactList(SysEmergencyContact sysEmergencyContact)
    {
        return sysEmergencyContactMapper.selectSysEmergencyContactList(sysEmergencyContact);
    }

    /**
     * 新增紧急联系人
     * 
     * @param sysEmergencyContact 紧急联系人
     * @return 结果
     */
    @Override
    public int insertSysEmergencyContact(SysEmergencyContact sysEmergencyContact)
    {
        sysEmergencyContact.setCreateTime(DateUtils.getNowDate());
        sysEmergencyContact.setId(UuidUtils.getUUID());
        return sysEmergencyContactMapper.insertSysEmergencyContact(sysEmergencyContact);
    }

    /**
     * 修改紧急联系人
     * 
     * @param sysEmergencyContact 紧急联系人
     * @return 结果
     */
    @Override
    public int updateSysEmergencyContact(SysEmergencyContact sysEmergencyContact)
    {
        return sysEmergencyContactMapper.updateSysEmergencyContact(sysEmergencyContact);
    }

    /**
     * 批量删除紧急联系人
     * 
     * @param ids 需要删除的紧急联系人主键
     * @return 结果
     */
    @Override
    public int deleteSysEmergencyContactByIds(String[] ids)
    {
        return sysEmergencyContactMapper.deleteSysEmergencyContactByIds(ids);
    }

    /**
     * 删除紧急联系人信息
     * 
     * @param id 紧急联系人主键
     * @return 结果
     */
    @Override
    public int deleteSysEmergencyContactById(String id)
    {
        return sysEmergencyContactMapper.deleteSysEmergencyContactById(id);
    }
}
