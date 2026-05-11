package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.exception.ServiceException;
import com.youlu.system.domain.MerchantApplication;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.ProfitRecords;
import com.youlu.system.domain.UserRoleRel;
import com.youlu.system.mapper.MerchantApplicationMapper;
import com.youlu.system.mapper.OrdersMapper;
import com.youlu.system.mapper.ProfitRecordsMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.mapper.UserRoleRelMapper;
import com.youlu.system.service.IProfitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 分润服务实现
 * <p>
 * 包含三级分销分润和采购商城商家绑定业务员分润。
 * 三级分销分润规则：
 * - 推广员：伞下非业务员用户下单，获订单商品价格10%（屏蔽规则：下级升级为推广员后不再获得）
 * - 经理：直接下级推广员本人下单获10% + 伞下所有用户下单获1%
 * - 总监：直接下级经理本人下单获10% + 伞下所有用户下单获1%
 * </p>
 *
 * @author water
 */
@Service
public class ProfitServiceImpl extends ServiceImpl<ProfitRecordsMapper, ProfitRecords> implements IProfitService {

    private static final Logger log = LoggerFactory.getLogger(ProfitServiceImpl.class);

    /** 推广员10%分润比例 */
    private static final BigDecimal PROMOTER_RATE = new BigDecimal("0.10");

    /** 管理奖励1%分润比例 */
    private static final BigDecimal MANAGEMENT_RATE = new BigDecimal("0.01");

    /** 商家绑定业务员1%分润比例 */
    private static final BigDecimal MERCHANT_BINDING_RATE = new BigDecimal("0.01");

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private UserRoleRelMapper userRoleRelMapper;

    @Autowired
    private MerchantApplicationMapper merchantApplicationMapper;

    @Autowired
    private ProfitRecordsMapper profitRecordsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateAndDistributeProfit(Orders order) {
        // 幂等检查：分润已发放则跳过
        if (order.getProfitDistributed() != null && order.getProfitDistributed() == 1) {
            log.info("订单{}分润已发放过，跳过", order.getOrderNo());
            return;
        }

        // 重新从数据库读取，获取最新的 profitDistributed 标志
        Orders dbOrder = ordersMapper.selectById(order.getId());
        if (dbOrder == null) {
            log.warn("订单{}不存在，跳过分润", order.getOrderNo());
            return;
        }
        if (Integer.valueOf(1).equals(dbOrder.getProfitDistributed())) {
            log.info("订单{}分润已发放过（并发检查），跳过", order.getOrderNo());
            return;
        }

        List<ProfitRecords> profitList = new ArrayList<>();

        // ========= 1. 三级分销分润（基于上级链） =========
        Long buyerId = dbOrder.getUserId();
        BigDecimal orderAmount = dbOrder.getProductAmount();

        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("订单{}商品价格为0或为空，跳过分润", dbOrder.getOrderNo());
            markOrderProfitDistributed(dbOrder.getId());
            return;
        }

        // 获取下单用户的所有上级链（从直接上级到根节点）
        List<Long> ancestorIds = getAncestorIds(buyerId);
        if (!ancestorIds.isEmpty()) {
            // 批量查询上级用户角色
            Map<Long, Set<String>> userRolesMap = getUserRoles(new ArrayList<>(ancestorIds));
            // 获取下单用户角色
            Set<String> buyerRoles = getUserRoles(Collections.singletonList(buyerId))
                    .getOrDefault(buyerId, Collections.emptySet());
            // 判断下单用户是否为非业务员（普通用户或会员）
            boolean isBuyerNonBusiness = !buyerRoles.contains("promoter")
                    && !buyerRoles.contains("manager")
                    && !buyerRoles.contains("director");

            // 获取每个上级的直接下级列表（用于判断直接关系）
            Map<Long, List<Long>> childrenMap = getChildrenMap(ancestorIds);

            // 1.1 管理奖励：经理/总监伞下所有用户下单获1%
            for (Long ancestorId : ancestorIds) {
                Set<String> roles = userRolesMap.getOrDefault(ancestorId, Collections.emptySet());
                if (roles.contains("manager") || roles.contains("director")) {
                    BigDecimal amount = orderAmount.multiply(MANAGEMENT_RATE).setScale(2, RoundingMode.HALF_UP);
                    if (amount.compareTo(BigDecimal.ZERO) > 0) {
                        String roleCode = roles.contains("director") ? "director" : "manager";
                        profitList.add(buildProfitRecord(ancestorId, dbOrder.getId(), dbOrder.getOrderNo(),
                                roleCode, "management_bonus", amount, orderAmount,
                                roleCode.equals("director") ? "总监管理奖励1%" : "经理管理奖励1%"));
                    }
                }
            }

            // 1.2 订单利润：10%
            // 向上找到第一个推广员，给伞下非业务员用户订单发放10%
            if (isBuyerNonBusiness) {
                Long firstPromoterId = findFirstPromoter(ancestorIds, userRolesMap);
                if (firstPromoterId != null) {
                    BigDecimal amount = orderAmount.multiply(PROMOTER_RATE).setScale(2, RoundingMode.HALF_UP);
                    if (amount.compareTo(BigDecimal.ZERO) > 0) {
                        profitList.add(buildProfitRecord(firstPromoterId, dbOrder.getId(), dbOrder.getOrderNo(),
                                "promoter", "order_profit", amount, orderAmount,
                                "伞下非业务员订单利润10%"));
                    }
                }
            }

            // 1.3 经理/总监对直接下级本人的10%订单利润
            for (Long ancestorId : ancestorIds) {
                Set<String> roles = userRolesMap.getOrDefault(ancestorId, Collections.emptySet());
                List<Long> directChildren = childrenMap.getOrDefault(ancestorId, Collections.emptyList());

                // 经理：直接下级是推广员且该推广员是下单用户
                if (roles.contains("manager") && directChildren.contains(buyerId) && buyerRoles.contains("promoter")) {
                    BigDecimal amount = orderAmount.multiply(PROMOTER_RATE).setScale(2, RoundingMode.HALF_UP);
                    profitList.add(buildProfitRecord(ancestorId, dbOrder.getId(), dbOrder.getOrderNo(),
                            "manager", "order_profit", amount, orderAmount,
                            "直接下级推广员本人订单利润10%"));
                }

                // 总监：直接下级是经理且该经理是下单用户
                if (roles.contains("director") && directChildren.contains(buyerId) && buyerRoles.contains("manager")) {
                    BigDecimal amount = orderAmount.multiply(PROMOTER_RATE).setScale(2, RoundingMode.HALF_UP);
                    profitList.add(buildProfitRecord(ancestorId, dbOrder.getId(), dbOrder.getOrderNo(),
                            "director", "order_profit", amount, orderAmount,
                            "直接下级经理本人订单利润10%"));
                }
            }
        }

        // ========= 2. 采购商城商家绑定业务员分润 =========
        if (isPurchaseMallOrder(dbOrder)) {
            Long businessUserId = getMerchantBindingBusinessUserId(dbOrder.getMerchantId());
            if (businessUserId != null) {
                BigDecimal amount = orderAmount.multiply(MERCHANT_BINDING_RATE).setScale(2, RoundingMode.HALF_UP);
                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    String role = getBusinessUserRole(businessUserId);
                    profitList.add(buildProfitRecord(businessUserId, dbOrder.getId(), dbOrder.getOrderNo(),
                            role, "merchant_binding_bonus", amount, orderAmount,
                            "采购商城商家绑定业务员奖励1%"));
                }
            }
        }

        // ========= 执行入账 =========
        for (ProfitRecords record : profitList) {
            increaseUserBalance(record.getUserId(), record.getAmount());
            profitRecordsMapper.insert(record);
            log.info("用户{}获得分润{}元，类型：{}，订单号{}",
                    record.getUserId(), record.getAmount(), record.getType(), dbOrder.getOrderNo());
        }

        // 标记订单分润已发放
        markOrderProfitDistributed(dbOrder.getId());
        log.info("订单{}分润发放完成，共{}条记录", dbOrder.getOrderNo(), profitList.size());
    }

    /**
     * 获取用户的所有上级用户ID（从直接上级到根）
     */
    private List<Long> getAncestorIds(Long userId) {
        List<Long> ancestors = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        Long current = userId;
        int maxDepth = 20; // 防止循环引用导致死循环
        while (maxDepth-- > 0) {
            SysUser user = sysUserMapper.selectUserById(current);
            if (user == null || user.getParentId() == null || user.getParentId() <= 0) {
                break;
            }
            if (visited.contains(user.getParentId())) {
                log.warn("检测到循环引用，用户{}的上级链存在环", current);
                break;
            }
            visited.add(user.getParentId());
            ancestors.add(user.getParentId());
            current = user.getParentId();
        }
        return ancestors;
    }

    /**
     * 批量查询用户角色
     */
    private Map<Long, Set<String>> getUserRoles(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<UserRoleRel> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(UserRoleRel::getUserId, userIds)
                .eq(UserRoleRel::getAuditStatus, "approved")
                .eq(UserRoleRel::getDelFlag, "0");
        List<UserRoleRel> rels = userRoleRelMapper.selectList(wrapper);
        Map<Long, Set<String>> map = new HashMap<>();
        for (UserRoleRel rel : rels) {
            map.computeIfAbsent(rel.getUserId(), k -> new HashSet<>()).add(rel.getRoleCode());
        }
        return map;
    }

    /**
     * 获取用户集合中每个用户的直接下级ID列表
     */
    private Map<Long, List<Long>> getChildrenMap(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysUser::getParentId, userIds)
                .eq(SysUser::getDelFlag, "0");
        List<SysUser> children = sysUserMapper.selectList(wrapper);
        Map<Long, List<Long>> map = new HashMap<>();
        for (SysUser child : children) {
            map.computeIfAbsent(child.getParentId(), k -> new ArrayList<>()).add(child.getUserId());
        }
        return map;
    }

    /**
     * 向上找到第一个推广员
     * <p>
     * 屏蔽规则：一旦某下级用户升级为推广员或更高等级，
     * 则该下级及其所有伞下用户的订单，该推广员不再获得10%订单利润。
     * 因此只找最近的第一个推广员。
     * </p>
     */
    private Long findFirstPromoter(List<Long> ancestorIds, Map<Long, Set<String>> userRolesMap) {
        for (Long ancestorId : ancestorIds) {
            Set<String> roles = userRolesMap.getOrDefault(ancestorId, Collections.emptySet());
            if (roles.contains("promoter") || roles.contains("manager") || roles.contains("director")) {
                // 找到最近的业务员
                if (roles.contains("promoter")) {
                    return ancestorId;
                }
                // 如果是经理或总监，也视为有推广员资格（角色可叠加）
                return ancestorId;
            }
        }
        return null;
    }

    /**
     * 构建分润记录对象
     */
    private ProfitRecords buildProfitRecord(Long userId, Long orderId, String orderNo,
                                            String roleCode, String type,
                                            BigDecimal amount, BigDecimal orderAmount,
                                            String remark) {
        ProfitRecords record = new ProfitRecords();
        record.setUserId(userId);
        record.setOrderId(orderId);
        record.setOrderNo(orderNo);
        record.setRoleCode(roleCode);
        record.setType(type);
        record.setAmount(amount);
        record.setOrderAmount(orderAmount);
        record.setRemark(remark);
        record.setCreateBy("system");
        record.setDelFlag("0");
        return record;
    }

    /**
     * 增加用户余额
     */
    private void increaseUserBalance(Long userId, BigDecimal amount) {
        int rows = sysUserMapper.increaseBalance(userId, amount);
        if (rows == 0) {
            throw new ServiceException("分润入账失败，用户不存在：" + userId);
        }
    }

    /**
     * 标记订单分润已发放
     */
    private void markOrderProfitDistributed(Long orderId) {
        Orders update = new Orders();
        update.setId(orderId);
        update.setProfitDistributed(1);
        ordersMapper.updateById(update);
    }

    /**
     * 判断订单是否为采购商城订单
     */
    private boolean isPurchaseMallOrder(Orders order) {
        return "purchase".equals(order.getMallType());
    }

    /**
     * 获取商家绑定的业务员ID
     */
    private Long getMerchantBindingBusinessUserId(Long merchantId) {
        if (merchantId == null) {
            return null;
        }
        LambdaQueryWrapper<MerchantApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantApplication::getUserId, merchantId)
                .eq(MerchantApplication::getStatus, "approved")
                .eq(MerchantApplication::getDelFlag, "0");
        MerchantApplication app = merchantApplicationMapper.selectOne(wrapper);
        return app != null ? app.getPromoterId() : null;
    }

    /**
     * 获取用户的业务员角色（用于分润记录中的roleCode）
     */
    private String getBusinessUserRole(Long userId) {
        Set<String> roles = getUserRoles(Collections.singletonList(userId))
                .getOrDefault(userId, Collections.emptySet());
        if (roles.contains("director")) {
            return "director";
        }
        if (roles.contains("manager")) {
            return "manager";
        }
        if (roles.contains("promoter")) {
            return "promoter";
        }
        return "business";
    }
}
