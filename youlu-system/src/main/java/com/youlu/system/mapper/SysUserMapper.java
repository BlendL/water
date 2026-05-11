package com.youlu.system.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.youlu.common.core.domain.entity.SysUser;

/**
 * 用户表 数据层
 *
 * @author ruoyi
 */
public interface SysUserMapper extends BaseMapper<SysUser> {
    /**
     * 根据条件分页查询用户列表
     *
     * @param sysUser 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUserList(SysUser sysUser);

    /**
     * 根据条件分页查询已配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectAllocatedList(SysUser user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUnallocatedList(SysUser user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public SysUser selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    public SysUser selectUserById(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SysUser user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SysUser user);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    public int updateUserAvatar(@Param("userName") String userName, @Param("avatar") String avatar);

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(@Param("userName") String userName, @Param("password") String password);

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserById(Long userId);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    public int deleteUserByIds(Long[] userIds);

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    public SysUser checkUserNameUnique(String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    public SysUser checkPhoneUnique(String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    public SysUser checkEmailUnique(String email);

    /**
     * 根据openid查询用户
     *
     * @param openid 微信openid
     * @return 用户信息
     */
    public SysUser selectByOpenid(@Param("openid") String openid);

    /**
     * 统计直接下级推广员数量
     *
     * @param userId 用户ID
     * @return 数量
     */
    public int countDirectChildrenPromoters(@Param("userId") Long userId);

    /**
     * 根据邀请码查询用户
     *
     * @param inviteCode 邀请码
     * @return 用户信息
     */
    public SysUser selectByInviteCode(@Param("inviteCode") String inviteCode);

    /**
     * 更新用户星火值
     *
     * @param userId     用户ID
     * @param starPoints 星火值
     * @return 结果
     */
    public int updateStarPoints(@Param("userId") Long userId, @Param("starPoints") Long starPoints);

    /**
     * 更新用户余额
     *
     * @param userId  用户ID
     * @param balance 余额
     * @return 结果
     */
    public int updateBalance(@Param("userId") Long userId, @Param("balance") java.math.BigDecimal balance);


    /**
     * CAS方式更新用户星火值（防止并发超扣）
     *
     * @param userId    用户ID
     * @param oldPoints 旧星火值（乐观锁条件）
     * @param newPoints 新星火值
     * @return 影响行数（0表示CAS失败）
     */
    public int updateStarPointsCAS(@Param("userId") Long userId, @Param("oldPoints") Long oldPoints, @Param("newPoints") Long newPoints);

    /**
     * 增加用户余额（SQL层面原子操作 balance = balance + amount）
     *
     * @param userId 用户ID
     * @param amount 增加金额（必须为正数）
     * @return 影响行数
     */
    public int increaseBalance(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);

    /**
     * 扣减用户余额（SQL层面原子操作，带余额充足校验）
     *
     * @param userId 用户ID
     * @param amount 扣减金额（必须为正数）
     * @return 影响行数（0表示余额不足）
     */
    public int decreaseBalance(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);
}
