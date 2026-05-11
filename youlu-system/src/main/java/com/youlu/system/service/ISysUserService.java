package com.youlu.system.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.core.domain.model.connection.Connect;
import com.youlu.system.domain.DeliveryApplication;
import com.youlu.system.domain.MerchantApplication;
import com.youlu.system.domain.PromoterApplication;

/**
 * 用户 业务层
 *
 * @author ruoyi
 */
public interface ISysUserService extends IService<SysUser> {
    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUserList(SysUser user);

    /**
     * 根据条件分页查询已分配用户角色列表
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
     * 根据用户ID查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserRoleGroup(String userName);

    /**
     * 根据用户ID查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserPostGroup(String userName);

    /**
     * 校验用户名称是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean checkUserNameUnique(SysUser user);

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean checkPhoneUnique(SysUser user);

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean checkEmailUnique(SysUser user);

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    public void checkUserAllowed(SysUser user);

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    public void checkUserDataScope(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SysUser user);

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean registerUser(SysUser user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SysUser user);

    /**
     * 用户授权角色
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    public void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserStatus(SysUser user);

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserProfile(SysUser user);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    public boolean updateUserAvatar(String userName, String avatar);

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    public int resetPwd(SysUser user);

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(String userName, String password);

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
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName);

    /**
     * 微信小程序登录/注册
     *
     * @param code       微信登录凭证
     * @param inviteCode 邀请码（可选）
     * @return 用户信息
     */
    public SysUser wxLogin(String code, String inviteCode, String userId);

    /**
     * 会员充值处理
     *
     * @param userId    用户ID
     * @param paymentNo 支付订单号
     * @return 结果
     */
    public boolean rechargeVip(Long userId, String paymentNo);

    /**
     * 申请推广员
     *
     * @param userId 用户ID
     * @param paymentNo 支付订单号
     * @return 申请ID
     */
    public Long applyPromoter(Long userId, String paymentNo);

    /**
     * 处理会员充值支付成功回调
     *
     * @param paymentNo 支付订单号
     * @return 结果
     */
    public boolean handleVipPaymentSuccess(String paymentNo);

    /**
     * 处理推广员申请支付成功回调
     *
     * @param paymentNo 支付订单号
     * @param receivableNo 第三方流水号
     * @return 结果
     */
    public boolean handlePromoterPaymentSuccess(String paymentNo, String receivableNo);

    /**
     * 查询会员支付是否已处理成功
     *
     * @param paymentNo 支付订单号
     * @return 结果
     */
    public boolean isVipPaymentSuccess(String paymentNo);

    /**
     * 查询推广员支付是否已处理成功
     *
     * @param paymentNo 支付订单号
     * @return 结果
     */
    public boolean isPromoterPaymentSuccess(String paymentNo);

    /**
     * 申请商家
     *
     * @param userId          用户ID
     * @param businessLicense 营业执照
     * @param idCardFront     身份证正面
     * @param idCardBack      身份证背面
     * @param storePhoto      门店照片
     * @param serviceProviderId 服务商ID
     * @param promoterId      业务员ID
     * @return 结果
     */
    public Long applyMerchant(Long userId, String businessLicense, String idCardFront, String idCardBack,
                              String storePhoto, Long serviceProviderId, Long promoterId);

    /**
     * 申请配送员
     *
     * @param userId     用户ID
     * @param idCardFront 身份证正面
     * @param idCardBack  身份证背面
     * @param healthCert  健康证
     * @return 结果
     */
    public Long applyDelivery(Long userId, String idCardFront, String idCardBack, String healthCert);

    /**
     * 查询推广员申请列表
     *
     * @param application 推广员申请查询条件
     * @return 推广员申请列表
     */
    public List<PromoterApplication> selectPromoterApplicationList(PromoterApplication application);

    /**
     * 查询商家申请列表
     *
     * @param application 商家申请查询条件
     * @return 商家申请列表
     */
    public List<MerchantApplication> selectMerchantApplicationList(MerchantApplication application);

    /**
     * 查询配送员申请列表
     *
     * @param application 配送员申请查询条件
     * @return 配送员申请列表
     */
    public List<DeliveryApplication> selectDeliveryApplicationList(DeliveryApplication application);

    /**
     * 审核申请
     *
     * @param type          申请类型: promoter, merchant, delivery
     * @param applicationId 申请ID
     * @param approved      是否通过
     * @param rejectReason  拒绝原因
     * @param auditBy       审核人
     * @return 结果
     */
    public boolean auditApplication(String type, Long applicationId, boolean approved, String rejectReason, String auditBy);

    /**
     * 检查并执行晋升逻辑
     * 定时任务调用
     */
    public void checkAndPromote();

    /**
     * 获取用户角色代码列表
     *
     * @param userId 用户ID
     * @return 角色代码列表
     */
    public List<String> getUserRoleCodes(Long userId);

    /**
     * 开发阶段测试：直接切换用户身份
     *
     * @param userId 用户ID
     * @param identity 身份标识
     */
    public void debugGrantIdentity(Long userId, String identity);

    /**
     * 创建服务商
     *
     * @param userName 用户名
     * @param password    密码
     * @param nickName    昵称
     * @param serviceName 服务商名称
     * @param contactPhone 联系电话
     * @param region      服务区域
     * @return 服务商ID
     */
    public Long createServiceProvider(String userName, String password, String nickName,
                                      String serviceName, String contactPhone, String region);

    /**
     * 根据商家用户ID获取绑定的服务商用户ID
     *
     * @param merchantId 商家用户ID
     * @return 服务商用户ID
     */
    public Long getServiceProviderIdByMerchant(Long merchantId);

    /**
     * 增加星火值
     *
     * @param userId 用户ID
     * @param amount 增加数量
     * @param type   类型
     * @param relatedId 关联业务ID
     * @param remark 备注
     */
    public void addStarPoints(Long userId, Long amount, String type, String relatedId, String remark);

    /**
     * 根据邀请码查询用户
     *
     * @param inviteCode 邀请码
     * @return 用户信息
     */
    public SysUser selectUserByInviteCode(String inviteCode);
}
