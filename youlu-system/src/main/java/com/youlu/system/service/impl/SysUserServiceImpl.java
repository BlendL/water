package com.youlu.system.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Validator;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.core.domain.entity.SysRole;
import com.youlu.common.utils.IdUtils;
import com.youlu.common.utils.http.HttpUtils;
import com.youlu.system.domain.*;
import com.youlu.system.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import com.youlu.common.annotation.DataScope;
import com.youlu.common.constant.UserConstants;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.common.utils.StringUtils;
import com.youlu.common.utils.bean.BeanValidators;
import com.youlu.common.utils.spring.SpringUtils;
import com.youlu.system.service.ISysConfigService;
import com.youlu.system.service.ISysDeptService;
import com.youlu.system.service.ISysUserService;

/**
 * 用户 业务层处理
 * 
 * @author ruoyi
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService
{
    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);
    private static final String VIP_PREFIX = "VIP_";
    private static final java.math.BigDecimal PROMOTER_PAYMENT_AMOUNT = java.math.BigDecimal.valueOf(399);
    private static final String PROMOTER_STATUS_PENDING_PAYMENT = "pending_payment";
    private static final String PROMOTER_STATUS_PENDING_AUDIT = "pending_audit";
    private static final String PROMOTER_STATUS_APPROVED = "approved";
    private static final String PROMOTER_STATUS_REJECTED = "rejected";

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPostMapper postMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    protected Validator validator;

    @Autowired
    private UserRoleRelMapper userRoleRelMapper;

    @Autowired
    private PromoterApplicationMapper promoterApplicationMapper;

    @Autowired
    private MerchantApplicationMapper merchantApplicationMapper;

    @Autowired
    private DeliveryApplicationMapper deliveryApplicationMapper;

    @Autowired
    private ServiceProviderMapper serviceProviderMapper;

    @Autowired
    private StarPointRecordMapper starPointRecordMapper;

    /**
     * 根据条件分页查询用户列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUserList(SysUser user)
    {
        return userMapper.selectUserList(user);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectAllocatedList(SysUser user)
    {
        return userMapper.selectAllocatedList(user);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     * 
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUser> selectUnallocatedList(SysUser user)
    {
        return userMapper.selectUnallocatedList(user);
    }

    /**
     * 通过用户名查询用户
     * 
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByUserName(String userName)
    {
        return userMapper.selectUserByUserName(userName);
    }

    /**
     * 通过用户ID查询用户
     * 
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserById(Long userId)
    {
        return userMapper.selectUserById(userId);
    }

    /**
     * 查询用户所属角色组
     * 
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName)
    {
        List<SysRole> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysRole::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     * 
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName)
    {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysPost::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 校验用户名称是否唯一
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkUserNameUnique(user.getUserName());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkPhoneUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkEmailUnique(SysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        SysUser info = userMapper.checkEmailUnique(user.getEmail());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     * 
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(SysUser user)
    {
        if (StringUtils.isNotNull(user.getUserId()) && user.isAdmin())
        {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户是否有数据权限
     * 
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId)
    {
        if (!SysUser.isAdmin(SecurityUtils.getUserId()))
        {
            SysUser user = new SysUser();
            user.setUserId(userId);
            List<SysUser> users = SpringUtils.getAopProxy(this).selectUserList(user);
            if (StringUtils.isEmpty(users))
            {
                throw new ServiceException("没有权限访问用户数据！");
            }
        }
    }

    /**
     * 新增保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertUser(SysUser user)
    {
        // 新增用户信息
        user.setUserId(IdUtils.nextId());
        int rows = userMapper.insertUser(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }


    /**
     * 注册用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(SysUser user)
    {
        return userMapper.insertUser(user) > 0;
    }

    /**
     * 修改保存用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateUser(SysUser user)
    {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        return userMapper.updateUser(user);
    }

    /**
     * 用户授权角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional
    public void insertUserAuth(Long userId, Long[] roleIds)
    {
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户基本信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户头像
     * 
     * @param userName 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(String userName, String avatar)
    {
        return userMapper.updateUserAvatar(userName, avatar) > 0;
    }

    /**
     * 重置用户密码
     * 
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(SysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 重置用户密码
     * 
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    @Override
    public int resetUserPwd(String userName, String password)
    {
        return userMapper.resetUserPwd(userName, password);
    }

    /**
     * 新增用户角色信息
     * 
     * @param user 用户对象
     */
    public void insertUserRole(SysUser user)
    {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户岗位信息
     * 
     * @param user 用户对象
     */
    public void insertUserPost(SysUser user)
    {
        Long[] posts = user.getPostIds();
        if (StringUtils.isNotEmpty(posts))
        {
            // 新增用户与岗位管理
            List<SysUserPost> list = new ArrayList<SysUserPost>(posts.length);
            for (Long postId : posts)
            {
                SysUserPost up = new SysUserPost();
                up.setUserId(user.getUserId());
                up.setPostId(postId);
                list.add(up);
            }
            userPostMapper.batchUserPost(list);
        }
    }

    /**
     * 新增用户角色信息
     * 
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds)
    {
        if (StringUtils.isNotEmpty(roleIds))
        {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<SysUserRole>(roleIds.length);
            for (Long roleId : roleIds)
            {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 通过用户ID删除用户
     * 
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserById(Long userId)
    {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds)
    {
        for (Long userId : userIds)
        {
            checkUserAllowed(new SysUser(userId));
            checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     * 
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName)
    {
        if (StringUtils.isNull(userList) || userList.size() == 0)
        {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (SysUser user : userList)
        {
            try
            {
                // 验证是否存在这个用户
                SysUser u = userMapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u))
                {
                    BeanValidators.validateWithException(validator, user);
                    deptService.checkDeptDataScope(user.getDeptId());
                    String password = configService.selectConfigByKey("sys.user.initPassword");
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insertUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                }
                else if (isUpdateSupport)
                {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    deptService.checkDeptDataScope(user.getDeptId());
                    user.setUserId(u.getUserId());
                    user.setUpdateBy(operName);
                    userMapper.updateUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public SysUser wxLogin(String code, String inviteCode, String userId)
    {
        if(userId == null){
            userId = "openid";
        }

        String url = "https://api.weixin.qq.com/sns/jscode2session?" +
                "appid=wx0a012a024cdee163" + "&" +
                "secret=957421ec35fd6f0f07239bc20d4c44b7" + "&" +
                "js_code=" + code + "&" +
                "grant_type=authorization_code";
        String content = HttpUtils.doGet(url, "UTF-8", 100, 1000);
        log.info("微信登录返回: {}", content);
        JSONObject json = JSONUtil.parseObj(content);
//        String openId = json.getStr("openid");
//        String sessionKey = json.getStr("session_key");

        String openId = userId;
        String sessionKey = userId + "session_key";

        if (StringUtils.isBlank(openId))
        {
            throw new ServiceException("微信登录失败，请重试");
        }

        SysUser user = userMapper.selectByOpenid(openId);
        if (user == null)
        {
            user = new SysUser();
            user.setUserId(IdUtils.nextId());
            user.setUserName("wx_" + openId.substring(0, Math.min(10, openId.length())));
            user.setNickName("微信用户");
            user.setOpenid(openId);
            user.setSessionKey(sessionKey);
            user.setInviteCode(generateInviteCode());
            user.setStarPoints(0L);
            user.setBalance(java.math.BigDecimal.ZERO);
            user.setIsVip(0);
            user.setParentId(0L);
            user.setStatus("0");
            user.setDelFlag("0");
            user.setPassword(SecurityUtils.encryptPassword("123456"));
            userMapper.insertUser(user);

            if (StringUtils.isNotBlank(inviteCode))
            {
                SysUser parent = userMapper.selectByInviteCode(inviteCode);
                if (parent != null)
                {
                    user.setParentId(parent.getUserId());
                    userMapper.updateUser(user);
                }
            }
        }
        else
        {
            user.setSessionKey(sessionKey);
            userMapper.updateUser(user);
        }

        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rechargeVip(Long userId, String paymentNo)
    {
        if (isVipPaymentSuccess(paymentNo))
        {
            return true;
        }

        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
        {
            throw new ServiceException("用户不存在");
        }
        if (user.getIsVip() == 1)
        {
            throw new ServiceException("您已是会员");
        }

        user.setIsVip(1);
        Date now = new Date();
        user.setVipExpireTime(new Date(now.getTime() + 365L * 24 * 60 * 60 * 1000));
        userMapper.updateUser(user);

        addStarPoints(userId, 30L, "vip_gift", paymentNo, "会员充值赠送30星火值");

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyPromoter(Long userId, String paymentNo)
    {
        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
        {
            throw new ServiceException("用户不存在");
        }
        List<String> roleCodes = getUserRoleCodes(userId);
        if (roleCodes.contains("promoter"))
        {
            throw new ServiceException("您已是推广员");
        }

        int inviteCount = countDirectChildren(userId);
        if (inviteCount < 10)
        {
            throw new ServiceException("分享注册客户未达到10人");
        }

        LambdaQueryWrapper<PromoterApplication> paymentWrapper = new LambdaQueryWrapper<>();
        paymentWrapper.eq(PromoterApplication::getUserId, userId)
                .eq(PromoterApplication::getPaymentNo, paymentNo);
        PromoterApplication samePayment = promoterApplicationMapper.selectOne(paymentWrapper);
        if (samePayment != null)
        {
            return samePayment.getId();
        }

        LambdaQueryWrapper<PromoterApplication> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(PromoterApplication::getUserId, userId)
                .in(PromoterApplication::getStatus, PROMOTER_STATUS_PENDING_PAYMENT, PROMOTER_STATUS_PENDING_AUDIT);
        PromoterApplication pending = promoterApplicationMapper.selectOne(pendingWrapper);
        if (pending != null)
        {
            if (PROMOTER_STATUS_PENDING_AUDIT.equals(pending.getStatus()))
            {
                throw new ServiceException("您已有已支付待审核的推广员申请");
            }
            pending.setInviteCount(inviteCount);
            pending.setPaymentAmount(PROMOTER_PAYMENT_AMOUNT);
            pending.setPaymentNo(paymentNo);
            promoterApplicationMapper.updateById(pending);
            return pending.getId();
        }

        PromoterApplication application = new PromoterApplication();
        application.setUserId(userId);
        application.setInviteCount(inviteCount);
        application.setPaymentAmount(PROMOTER_PAYMENT_AMOUNT);
        application.setPaymentNo(paymentNo);
        application.setStatus(PROMOTER_STATUS_PENDING_PAYMENT);
        application.setCreateTime(new Date());
        promoterApplicationMapper.insert(application);
        return application.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleVipPaymentSuccess(String paymentNo)
    {
        Long userId = parseUserId(paymentNo, VIP_PREFIX);
        return rechargeVip(userId, paymentNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePromoterPaymentSuccess(String paymentNo, String receivableNo)
    {
        LambdaQueryWrapper<PromoterApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PromoterApplication::getPaymentNo, paymentNo);
        PromoterApplication application = promoterApplicationMapper.selectOne(queryWrapper);
        if (application == null)
        {
            throw new ServiceException("推广员申请不存在");
        }
        if (PROMOTER_STATUS_APPROVED.equals(application.getStatus()))
        {
            return true;
        }
        if (PROMOTER_STATUS_REJECTED.equals(application.getStatus()))
        {
            throw new ServiceException("推广员申请已被拒绝");
        }
        if (PROMOTER_STATUS_PENDING_AUDIT.equals(application.getStatus()))
        {
            return true;
        }
        if (!PROMOTER_STATUS_PENDING_PAYMENT.equals(application.getStatus()))
        {
            throw new ServiceException("推广员申请状态异常");
        }

        application.setStatus(PROMOTER_STATUS_PENDING_AUDIT);
        application.setAuditBy(null);
        application.setRejectReason(null);
        application.setUpdateTime(new Date());
        promoterApplicationMapper.updateById(application);
        return true;
    }

    @Override
    public boolean isVipPaymentSuccess(String paymentNo)
    {
        LambdaQueryWrapper<StarPointRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StarPointRecord::getType, "vip_gift")
                .eq(StarPointRecord::getRelatedId, paymentNo);
        return starPointRecordMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public boolean isPromoterPaymentSuccess(String paymentNo)
    {
        LambdaQueryWrapper<PromoterApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PromoterApplication::getPaymentNo, paymentNo)
                .in(PromoterApplication::getStatus, PROMOTER_STATUS_PENDING_AUDIT, PROMOTER_STATUS_APPROVED);
        return promoterApplicationMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyMerchant(Long userId, String businessLicense, String idCardFront, String idCardBack,
                              String storePhoto, Long serviceProviderId, Long promoterId)
    {
        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
        {
            throw new ServiceException("用户不存在");
        }

        LambdaQueryWrapper<MerchantApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MerchantApplication::getUserId, userId)
                .eq(MerchantApplication::getStatus, "pending");
        if (merchantApplicationMapper.selectCount(queryWrapper) > 0)
        {
            throw new ServiceException("您已有待审核的商家申请");
        }

        MerchantApplication application = new MerchantApplication();
        application.setUserId(userId);
        application.setBusinessLicense(businessLicense);
        application.setIdCardFront(idCardFront);
        application.setIdCardBack(idCardBack);
        application.setStorePhoto(storePhoto);
        application.setServiceProviderId(serviceProviderId);
        application.setPromoterId(promoterId);
        application.setStatus("pending");
        merchantApplicationMapper.insert(application);

        user.setMerchantAuditStatus("pending");
        userMapper.updateUser(user);

        return application.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyDelivery(Long userId, String idCardFront, String idCardBack, String healthCert)
    {
        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
        {
            throw new ServiceException("用户不存在");
        }

        LambdaQueryWrapper<DeliveryApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DeliveryApplication::getUserId, userId)
                .eq(DeliveryApplication::getStatus, "pending");
        if (deliveryApplicationMapper.selectCount(queryWrapper) > 0)
        {
            throw new ServiceException("您已有待审核的配送员申请");
        }

        DeliveryApplication application = new DeliveryApplication();
        application.setUserId(userId);
        application.setIdCardFront(idCardFront);
        application.setIdCardBack(idCardBack);
        application.setHealthCert(healthCert);
        application.setStatus("pending");
        deliveryApplicationMapper.insert(application);

        user.setDeliveryAuditStatus("pending");
        userMapper.updateUser(user);

        return application.getId();
    }

    @Override
    public List<PromoterApplication> selectPromoterApplicationList(PromoterApplication application)
    {
        LambdaQueryWrapper<PromoterApplication> queryWrapper = new LambdaQueryWrapper<>();
        if (application != null)
        {
            queryWrapper.eq(application.getId() != null, PromoterApplication::getId, application.getId())
                    .eq(application.getUserId() != null, PromoterApplication::getUserId, application.getUserId())
                    .eq(StringUtils.isNotEmpty(application.getPaymentNo()), PromoterApplication::getPaymentNo, application.getPaymentNo())
                    .eq(StringUtils.isNotEmpty(application.getStatus()), PromoterApplication::getStatus, application.getStatus())
                    .eq(StringUtils.isNotEmpty(application.getAuditBy()), PromoterApplication::getAuditBy, application.getAuditBy());
        }
        queryWrapper.orderByDesc(PromoterApplication::getCreateTime);
        return promoterApplicationMapper.selectList(queryWrapper);
    }

    @Override
    public List<MerchantApplication> selectMerchantApplicationList(MerchantApplication application)
    {
        LambdaQueryWrapper<MerchantApplication> queryWrapper = new LambdaQueryWrapper<>();
        if (application != null)
        {
            queryWrapper.eq(application.getId() != null, MerchantApplication::getId, application.getId())
                    .eq(application.getUserId() != null, MerchantApplication::getUserId, application.getUserId())
                    .eq(StringUtils.isNotEmpty(application.getStatus()), MerchantApplication::getStatus, application.getStatus())
                    .eq(application.getServiceProviderId() != null, MerchantApplication::getServiceProviderId, application.getServiceProviderId())
                    .eq(application.getPromoterId() != null, MerchantApplication::getPromoterId, application.getPromoterId())
                    .eq(StringUtils.isNotEmpty(application.getAuditBy()), MerchantApplication::getAuditBy, application.getAuditBy());
        }
        queryWrapper.orderByDesc(MerchantApplication::getCreateTime);
        return merchantApplicationMapper.selectList(queryWrapper);
    }

    @Override
    public List<DeliveryApplication> selectDeliveryApplicationList(DeliveryApplication application)
    {
        LambdaQueryWrapper<DeliveryApplication> queryWrapper = new LambdaQueryWrapper<>();
        if (application != null)
        {
            queryWrapper.eq(application.getId() != null, DeliveryApplication::getId, application.getId())
                    .eq(application.getUserId() != null, DeliveryApplication::getUserId, application.getUserId())
                    .eq(StringUtils.isNotEmpty(application.getStatus()), DeliveryApplication::getStatus, application.getStatus())
                    .eq(StringUtils.isNotEmpty(application.getAuditBy()), DeliveryApplication::getAuditBy, application.getAuditBy());
        }
        queryWrapper.orderByDesc(DeliveryApplication::getCreateTime);
        return deliveryApplicationMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditApplication(String type, Long applicationId, boolean approved, String rejectReason, String auditBy)
    {
        Date auditTime = new Date();
        String status = approved ? PROMOTER_STATUS_APPROVED : PROMOTER_STATUS_REJECTED;

        if ("promoter".equals(type))
        {
            PromoterApplication application = promoterApplicationMapper.selectById(applicationId);
            if (application == null)
            {
                throw new ServiceException("申请不存在");
            }
            if (approved && !PROMOTER_STATUS_PENDING_AUDIT.equals(application.getStatus()))
            {
                throw new ServiceException("推广员申请未完成支付，不能审核通过");
            }
            if (!approved && !PROMOTER_STATUS_PENDING_AUDIT.equals(application.getStatus())
                    && !PROMOTER_STATUS_PENDING_PAYMENT.equals(application.getStatus()))
            {
                throw new ServiceException("推广员申请当前状态不可审核");
            }
            application.setStatus(status);
            application.setAuditTime(auditTime);
            application.setAuditBy(auditBy);
            application.setRejectReason(rejectReason);
            promoterApplicationMapper.updateById(application);

            if (approved)
            {
                addRoleToUser(application.getUserId(), "promoter");
                SysUser user = userMapper.selectUserById(application.getUserId());
                triggerParentPromotion(user != null ? user.getParentId() : null);
            }
        }
        else if ("merchant".equals(type))
        {
            MerchantApplication application = merchantApplicationMapper.selectById(applicationId);
            if (application == null)
            {
                throw new ServiceException("申请不存在");
            }
            application.setStatus(status);
            application.setAuditTime(auditTime);
            application.setAuditBy(auditBy);
            application.setRejectReason(rejectReason);
            merchantApplicationMapper.updateById(application);

            if (approved)
            {
                addRoleToUser(application.getUserId(), "merchant");
                SysUser user = userMapper.selectUserById(application.getUserId());
                user.setMerchantAuditStatus("approved");
                userMapper.updateUser(user);
            }
        }
        else if ("delivery".equals(type))
        {
            DeliveryApplication application = deliveryApplicationMapper.selectById(applicationId);
            if (application == null)
            {
                throw new ServiceException("申请不存在");
            }
            application.setStatus(status);
            application.setAuditTime(auditTime);
            application.setAuditBy(auditBy);
            application.setRejectReason(rejectReason);
            deliveryApplicationMapper.updateById(application);

            if (approved)
            {
                addRoleToUser(application.getUserId(), "delivery");
                SysUser user = userMapper.selectUserById(application.getUserId());
                user.setDeliveryAuditStatus("approved");
                userMapper.updateUser(user);
            }
        }
        else
        {
            throw new ServiceException("不支持的申请类型: " + type);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndPromote()
    {
        List<Long> promoterIds = userRoleRelMapper.selectUserIdsByRole("promoter");
        for (Long promoterId : promoterIds)
        {
            int directChildren = userMapper.countDirectChildrenPromoters(promoterId);
            if (directChildren >= 30)
            {
                List<String> roles = getUserRoleCodes(promoterId);
                if (!roles.contains("manager"))
                {
                    addRoleToUser(promoterId, "manager");
                    log.info("用户 {} 晋升为经理", promoterId);
                }
            }
        }

        List<Long> managerIds = userRoleRelMapper.selectUserIdsByRole("manager");
        for (Long managerId : managerIds)
        {
            List<Long> directManagerChildren = getDirectChildrenByRole(managerId, "manager");
            if (directManagerChildren.size() >= 10)
            {
                List<String> roles = getUserRoleCodes(managerId);
                if (!roles.contains("director"))
                {
                    addRoleToUser(managerId, "director");
                    log.info("用户 {} 晋升为总监", managerId);
                }
            }
        }
    }

    @Override
    public List<String> getUserRoleCodes(Long userId)
    {
        return userRoleRelMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void debugGrantIdentity(Long userId, String identity)
    {
        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
        {
            throw new ServiceException("用户不存在");
        }
        if (StringUtils.isEmpty(identity))
        {
            throw new ServiceException("身份标识不能为空");
        }

        String identityCode = identity.trim().toLowerCase();
        if (!"vip".equals(identityCode) && !"promoter".equals(identityCode)
                && !"manager".equals(identityCode) && !"director".equals(identityCode))
        {
            throw new ServiceException("仅支持切换为 vip/promoter/manager/director");
        }

        user.setIsVip(1);
        if (user.getVipExpireTime() == null || user.getVipExpireTime().before(new Date()))
        {
            user.setVipExpireTime(new Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000));
        }
        userMapper.updateUser(user);

        if (!"vip".equals(identityCode))
        {
            addRoleToUser(userId, identityCode);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createServiceProvider(String userName, String password, String nickName,
                                      String serviceName, String contactPhone, String region)
    {
        SysUser existUser = userMapper.selectUserByUserName(userName);
        if (existUser != null)
        {
            throw new ServiceException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUserId(IdUtils.nextId());
        user.setUserName(userName);
        user.setNickName(nickName);
        user.setPassword(SecurityUtils.encryptPassword(password));
        user.setInviteCode(generateInviteCode());
        user.setStarPoints(0L);
        user.setBalance(java.math.BigDecimal.ZERO);
        user.setIsVip(0);
        user.setParentId(0L);
        user.setStatus("0");
        user.setDelFlag("0");
        userMapper.insertUser(user);

        addRoleToUser(user.getUserId(), "service_provider");

        ServiceProvider serviceProvider = new ServiceProvider();
        serviceProvider.setUserId(user.getUserId());
        serviceProvider.setServiceName(serviceName);
        serviceProvider.setContactPhone(contactPhone);
        serviceProvider.setRegion(region);
        serviceProvider.setBalance(java.math.BigDecimal.ZERO);
        serviceProviderMapper.insert(serviceProvider);

        return serviceProvider.getId();
    }

    @Override
    public Long getServiceProviderIdByMerchant(Long merchantId)
    {
        MerchantApplication application = merchantApplicationMapper.selectOne(new LambdaQueryWrapper<MerchantApplication>()
                .eq(MerchantApplication::getUserId, merchantId)
                .eq(MerchantApplication::getStatus, "approved")
                .last("limit 1"));
        if (application == null || application.getServiceProviderId() == null)
        {
            return null;
        }
        ServiceProvider serviceProvider = serviceProviderMapper.selectById(application.getServiceProviderId());
        if (serviceProvider == null)
        {
            return null;
        }
        return serviceProvider.getUserId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStarPoints(Long userId, Long amount, String type, String relatedId, String remark)
    {
        SysUser user = userMapper.selectUserById(userId);
        if (user == null)
        {
            throw new ServiceException("用户不存在");
        }

        Long currentPoints = user.getStarPoints() != null ? user.getStarPoints() : 0L;
        user.setStarPoints(currentPoints + amount);
        userMapper.updateUser(user);

        StarPointRecord record = new StarPointRecord();
        record.setUserId(userId);
        record.setAmount(amount);
        record.setType(type);
        record.setRelatedId(relatedId);
        record.setRemark(remark);
        starPointRecordMapper.insert(record);
    }

    @Override
    public SysUser selectUserByInviteCode(String inviteCode)
    {
        return userMapper.selectByInviteCode(inviteCode);
    }

    private String generateInviteCode()
    {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++)
        {
            code.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        SysUser exist = userMapper.selectByInviteCode(code.toString());
        if (exist != null)
        {
            return generateInviteCode();
        }
        return code.toString();
    }

    private int countDirectChildren(Long userId)
    {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getParentId, userId)
                .eq(SysUser::getDelFlag, "0");
        return Math.toIntExact(userMapper.selectCount(queryWrapper));
    }

    private Long parseUserId(String sn, String prefix)
    {
        try
        {
            return Long.parseLong(sn.substring(prefix.length()));
        }
        catch (Exception e)
        {
            throw new ServiceException("支付单号格式错误");
        }
    }

    private void addRoleToUser(Long userId, String roleCode)
    {
        LambdaQueryWrapper<UserRoleRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRoleRel::getUserId, userId)
                .eq(UserRoleRel::getRoleCode, roleCode);
        if (userRoleRelMapper.selectCount(queryWrapper) > 0)
        {
            return;
        }

        UserRoleRel rel = new UserRoleRel();
        rel.setUserId(userId);
        rel.setRoleCode(roleCode);
        rel.setAuditStatus("approved");
        userRoleRelMapper.insert(rel);
    }

    private void triggerParentPromotion(Long parentId)
    {
        if (parentId == null || parentId <= 0)
        {
            return;
        }
        int directChildren = userMapper.countDirectChildrenPromoters(parentId);
        if (directChildren >= 30)
        {
            List<String> roles = getUserRoleCodes(parentId);
            if (!roles.contains("manager"))
            {
                addRoleToUser(parentId, "manager");
                log.info("用户 {} 晋升为经理", parentId);
            }
        }
    }

    private List<Long> getDirectChildrenByRole(Long userId, String roleCode)
    {
        LambdaQueryWrapper<SysUser> userQuery = new LambdaQueryWrapper<>();
        userQuery.eq(SysUser::getParentId, userId)
                .eq(SysUser::getDelFlag, "0");
        List<SysUser> children = userMapper.selectList(userQuery);

        List<Long> result = new ArrayList<>();
        for (SysUser child : children)
        {
            List<String> roles = getUserRoleCodes(child.getUserId());
            if (roles.contains(roleCode))
            {
                result.add(child.getUserId());
            }
        }
        return result;
    }
}
