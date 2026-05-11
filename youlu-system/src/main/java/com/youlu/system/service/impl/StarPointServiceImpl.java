package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.StarPointRecord;
import com.youlu.system.mapper.StarPointRecordMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.service.IStarPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 星火值服务实现
 *
 * @author water
 */
@Service
public class StarPointServiceImpl extends ServiceImpl<StarPointRecordMapper, StarPointRecord> implements IStarPointService {

    /** CAS重试最大次数 */
    private static final int MAX_CAS_RETRY = 3;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private StarPointRecordMapper starPointRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseStarPoints(Long userId, Long amount, String type, String relatedId, String remark) {
        if (amount == null || amount <= 0) {
            throw new ServiceException("增加数量必须为正数");
        }
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        Long oldPoints = user.getStarPoints() != null ? user.getStarPoints() : 0L;
        Long newPoints = oldPoints + amount;
        int rows = sysUserMapper.updateStarPointsCAS(userId, oldPoints, newPoints);
        if (rows == 0) {
            throw new ServiceException("星火值更新失败，请重试");
        }
        StarPointRecord record = new StarPointRecord();
        record.setUserId(userId);
        record.setAmount(amount);
        record.setType(type);
        record.setRelatedId(relatedId);
        record.setRemark(remark);
        record.setCreateBy(getOperator());
        starPointRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStarPoints(Long userId, Long amount, String type, String relatedId, String remark) {
        if (amount == null || amount <= 0) {
            throw new ServiceException("扣减数量必须为正数");
        }
        for (int retry = 0; retry < MAX_CAS_RETRY; retry++) {
            SysUser user = sysUserMapper.selectById(userId);
            if (user == null) {
                throw new ServiceException("用户不存在");
            }
            Long oldPoints = user.getStarPoints() != null ? user.getStarPoints() : 0L;
            if (oldPoints < amount) {
                throw new ServiceException("星火值余额不足");
            }
            Long newPoints = oldPoints - amount;
            int rows = sysUserMapper.updateStarPointsCAS(userId, oldPoints, newPoints);
            if (rows > 0) {
                StarPointRecord record = new StarPointRecord();
                record.setUserId(userId);
                record.setAmount(-amount);
                record.setType(type);
                record.setRelatedId(relatedId);
                record.setRemark(remark);
                record.setCreateBy(getOperator());
                starPointRecordMapper.insert(record);
                return;
            }
        }
        throw new ServiceException("星火值更新失败，请重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferStarPoints(Long fromUserId, Long toUserId, Long amount) {
        if (fromUserId.equals(toUserId)) {
            throw new ServiceException("不能转赠给自己");
        }
        SysUser toUser = sysUserMapper.selectById(toUserId);
        if (toUser == null) {
            throw new ServiceException("接收用户不存在");
        }
        decreaseStarPoints(fromUserId, amount, "transfer_out", "to:" + toUserId, "转赠星火值给用户" + toUserId);
        increaseStarPoints(toUserId, amount, "transfer_in", "from:" + fromUserId, "收到用户" + fromUserId + "转赠的星火值");
    }

    @Override
    public Long getUserStarPoints(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        return user != null ? (user.getStarPoints() != null ? user.getStarPoints() : 0L) : 0L;
    }

    @Override
    public List<StarPointRecord> listUserRecords(Long userId, String type) {
        LambdaQueryWrapper<StarPointRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StarPointRecord::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(StarPointRecord::getType, type);
        }
        wrapper.orderByDesc(StarPointRecord::getCreateTime);
        return starPointRecordMapper.selectList(wrapper);
    }

    private String getOperator() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception e) {
            return "system";
        }
    }
}
