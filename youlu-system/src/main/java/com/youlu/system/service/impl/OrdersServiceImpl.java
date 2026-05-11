package com.youlu.system.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.payment.entity.RefundLog;
import com.youlu.common.payment.entity.enums.CashierEnum;
import com.youlu.common.payment.entity.enums.PaymentMethodEnum;
import com.youlu.common.payment.kit.Payment;
import com.youlu.common.payment.kit.dto.PayParam;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.common.utils.SnowFlake;
import com.youlu.common.utils.StringUtils;
import com.youlu.common.utils.spring.SpringUtils;
import com.youlu.system.domain.GrabOrderPool;
import com.youlu.system.domain.MerchantApplication;
import com.youlu.system.domain.OrderItems;
import com.youlu.system.domain.Orders;
import com.youlu.system.domain.ProductExchange;
import com.youlu.system.domain.ProductMember;
import com.youlu.system.domain.ProductPlatform;
import com.youlu.system.domain.ProductPurchase;
import com.youlu.system.domain.ProductTeam;
import com.youlu.system.domain.UserAddress;
import com.youlu.system.domain.vo.CreateOrderParam;
import com.youlu.system.domain.vo.OrderDetailView;
import com.youlu.system.domain.vo.OrderItemParam;
import com.youlu.system.event.OrderCompletedEvent;
import com.youlu.system.mapper.GrabOrderPoolMapper;
import com.youlu.system.mapper.MerchantApplicationMapper;
import com.youlu.system.mapper.OrderItemsMapper;
import com.youlu.system.mapper.OrdersMapper;
import com.youlu.system.mapper.ProductExchangeMapper;
import com.youlu.system.mapper.ProductMemberMapper;
import com.youlu.system.mapper.ProductPlatformMapper;
import com.youlu.system.mapper.ProductPurchaseMapper;
import com.youlu.system.mapper.ProductTeamMapper;
import com.youlu.system.mapper.UserAddressMapper;
import com.youlu.system.service.IOrdersService;
import com.youlu.system.service.IProductService;
import com.youlu.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 订单服务实现
 *
 * @author water
 */
@Service
public class OrdersServiceImpl implements IOrdersService {

    private static final String STATUS_PENDING_PAYMENT = "0";
    private static final String STATUS_PENDING_MERCHANT_CONFIRM = "1";
    private static final String STATUS_PENDING_DELIVERY = "2";
    private static final String STATUS_DELIVERING = "3";
    private static final String STATUS_COMPLETED = "4";
    private static final String STATUS_CANCELED = "5";
    private static final String STATUS_REFUNDED = "6";
    private static final String DELIVERY_TYPE_SELF_PICKUP = "self_pickup";
    private static final String DELIVERY_TYPE_MERCHANT = "merchant_delivery";
    private static final String DELIVERY_TYPE_SERVICE_PROVIDER = "service_provider_delivery";
    private static final String DELIVERY_TYPE_DELIVERY_USER = "delivery_user_delivery";
    private static final String DELIVERY_MODE_PICKUP = "pickup";
    private static final String DELIVERY_MODE_DELIVERY = "delivery";
    private static final String DEL_FLAG_NORMAL = "0";
    private static final String GRAB_STATUS_PENDING = "0";
    private static final String GRAB_STATUS_GRABBED = "1";
    private static final String MERCHANT_ACCEPT_PENDING = "pending";
    private static final String MERCHANT_ACCEPT_ACCEPTED = "accepted";
    private static final String MERCHANT_ACCEPT_REJECTED = "rejected";
    private static final int SERVICE_PROVIDER_THRESHOLD = 10;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderItemsMapper orderItemsMapper;

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private ProductPlatformMapper productPlatformMapper;

    @Autowired
    private ProductMemberMapper productMemberMapper;

    @Autowired
    private ProductPurchaseMapper productPurchaseMapper;

    @Autowired
    private ProductTeamMapper productTeamMapper;

    @Autowired
    private ProductExchangeMapper productExchangeMapper;

    @Autowired
    private MerchantApplicationMapper merchantApplicationMapper;

    @Autowired
    private GrabOrderPoolMapper grabOrderPoolMapper;

    @Autowired
    private IProductService productService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayParam createOrder(Long userId, CreateOrderParam param) {
        if (userId == null) {
            throw new ServiceException("用户未登录");
        }
        if (param == null) {
            throw new ServiceException("下单参数不能为空");
        }
        if (param.getMerchantId() == null) {
            throw new ServiceException("商家信息不能为空");
        }
        if (StringUtils.isEmpty(param.getDeliveryMode())) {
            throw new ServiceException("配送方式不能为空");
        }
        if (!DELIVERY_MODE_PICKUP.equals(param.getDeliveryMode()) && !DELIVERY_MODE_DELIVERY.equals(param.getDeliveryMode())) {
            throw new ServiceException("配送方式不合法");
        }
        if (param.getItems() == null || param.getItems().isEmpty()) {
            throw new ServiceException("订单商品不能为空");
        }
        validateMerchant(param.getMerchantId());
        validateDuplicateItems(param.getItems());
        List<OrderItems> orderItems = new ArrayList<>();
        BigDecimal productAmount = BigDecimal.ZERO;
        BigDecimal deliveryFee = BigDecimal.ZERO;
        int totalQuantity = 0;
        for (OrderItemParam itemParam : param.getItems()) {
            OrderItems item = buildOrderItem(itemParam, param.getMerchantId());
            orderItems.add(item);
            productAmount = productAmount.add(item.getTotalPrice());
            totalQuantity += item.getQuantity();
            deliveryFee = deliveryFee.max(resolveDeliveryFee(itemParam));
        }
        if (totalQuantity < SERVICE_PROVIDER_THRESHOLD && DELIVERY_MODE_PICKUP.equals(param.getDeliveryMode())) {
            deliveryFee = BigDecimal.ZERO;
        }
        Orders order = new Orders();
        Date now = new Date();
        order.setOrderNo(buildOrderNo());
        order.setUserId(userId);
        order.setMerchantId(param.getMerchantId());
        order.setServiceProviderId(resolveServiceProviderUserId(param.getMerchantId(), totalQuantity));
        order.setProductAmount(productAmount);
        order.setDeliveryFee(deliveryFee);
        order.setTotalAmount(productAmount.add(deliveryFee));
        order.setQuantity(totalQuantity);
        order.setDeliveryMode(param.getDeliveryMode());
        order.setDeliveryType(resolveDeliveryType(totalQuantity, param.getDeliveryMode()));
        order.setAddressId(resolveAddressId(userId, totalQuantity, param.getDeliveryMode(), param.getAddressId()));
        order.setStatus(STATUS_PENDING_PAYMENT);
        order.setMerchantAcceptStatus(totalQuantity >= SERVICE_PROVIDER_THRESHOLD ? null : MERCHANT_ACCEPT_PENDING);
        order.setDeliveryUserId(null);
        order.setPaymentMethod(null);
        order.setPaymentReceivableNo(null);
        order.setStockRestored(0);
        order.setEventDistributed(0);
        order.setStarPointsDistributed(0);
        order.setProfitDistributed(0);
        order.setRemark(param.getRemark());
        order.setCreateBy(SecurityUtils.getUsername());
        order.setCreateTime(now);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        order.setDelFlag(DEL_FLAG_NORMAL);
        ordersMapper.insert(order);
        for (OrderItems item : orderItems) {
            item.setOrderId(order.getId());
            item.setCreateBy(order.getCreateBy());
            item.setCreateTime(now);
            item.setUpdateBy(order.getUpdateBy());
            item.setUpdateTime(now);
            item.setDelFlag(DEL_FLAG_NORMAL);
            orderItemsMapper.insert(item);
            deductProductStock(item.getMallType(), item.getProductId(), item.getQuantity());
        }
        PayParam payParam = new PayParam();
        payParam.setOrderType(CashierEnum.ORDER.name());
        payParam.setClientType("MP");
        payParam.setSn(PAYMENT_PREFIX + order.getOrderNo());
        return payParam;
    }

    @Override
    public List<Orders> selectUserOrders(Long userId, String status) {
        return ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getUserId, userId)
                .eq(StringUtils.isNotEmpty(status), Orders::getStatus, status)
                .eq(Orders::getDelFlag, DEL_FLAG_NORMAL)
                .orderByDesc(Orders::getCreateTime));
    }

    @Override
    public OrderDetailView selectUserOrderDetail(Long userId, String orderNo) {
        Orders order = getOrderByNo(orderNo);
        if (!order.getUserId().equals(userId)) {
            throw new ServiceException("无权查看该订单");
        }
        OrderDetailView view = new OrderDetailView();
        view.setOrder(order);
        if (order.getAddressId() != null) {
            view.setAddress(userAddressMapper.selectById(order.getAddressId()));
        }
        view.setItems(selectOrderItems(order.getId()));
        return view;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, String orderNo) {
        Orders order = getOrderByNo(orderNo);
        if (!order.getUserId().equals(userId)) {
            throw new ServiceException("无权取消该订单");
        }
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus()) && !STATUS_PENDING_MERCHANT_CONFIRM.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持取消");
        }
        if (STATUS_PENDING_MERCHANT_CONFIRM.equals(order.getStatus())) {
            restoreProductStock(order);
        }
        Date now = new Date();
        order.setStatus(STATUS_CANCELED);
        order.setCancelTime(now);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long userId, String orderNo) {
        Orders order = getOrderByNo(orderNo);
        if (!order.getUserId().equals(userId)) {
            throw new ServiceException("无权确认收货");
        }
        if (!STATUS_DELIVERING.equals(order.getStatus()) && !STATUS_PENDING_DELIVERY.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持确认收货");
        }
        Date now = new Date();
        order.setStatus(STATUS_COMPLETED);
        order.setCompleteTime(now);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
        publishCompletedEvent(order);
    }

    @Override
    public List<Orders> selectMerchantOrders(Long merchantId, String status) {
        return ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getMerchantId, merchantId)
                .eq(StringUtils.isNotEmpty(status), Orders::getStatus, status)
                .eq(Orders::getDelFlag, DEL_FLAG_NORMAL)
                .orderByDesc(Orders::getCreateTime));
    }

    @Override
    public List<Orders> selectServiceProviderOrders(Long serviceProviderId, String status) {
        return ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getServiceProviderId, serviceProviderId)
                .eq(Orders::getDeliveryType, DELIVERY_TYPE_SERVICE_PROVIDER)
                .eq(StringUtils.isNotEmpty(status), Orders::getStatus, status)
                .eq(Orders::getDelFlag, DEL_FLAG_NORMAL)
                .orderByDesc(Orders::getCreateTime));
    }

    @Override
    public List<GrabOrderPool> selectGrabOrderPoolList() {
        return grabOrderPoolMapper.selectList(new LambdaQueryWrapper<GrabOrderPool>()
                .eq(GrabOrderPool::getStatus, GRAB_STATUS_PENDING)
                .eq(GrabOrderPool::getDelFlag, DEL_FLAG_NORMAL)
                .orderByAsc(GrabOrderPool::getExpireTime)
                .orderByDesc(GrabOrderPool::getCreateTime));
    }

    @Override
    public List<Orders> selectDeliveryOrders(Long deliveryUserId, String status) {
        return ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getDeliveryUserId, deliveryUserId)
                .eq(StringUtils.isNotEmpty(status), Orders::getStatus, status)
                .eq(Orders::getDelFlag, DEL_FLAG_NORMAL)
                .orderByDesc(Orders::getCreateTime));
    }

    @Override
    public List<Orders> selectAdminOrders(String orderNo, Long userId, Long merchantId, String status) {
        return ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(StringUtils.isNotEmpty(orderNo), Orders::getOrderNo, orderNo)
                .eq(userId != null, Orders::getUserId, userId)
                .eq(merchantId != null, Orders::getMerchantId, merchantId)
                .eq(StringUtils.isNotEmpty(status), Orders::getStatus, status)
                .eq(Orders::getDelFlag, DEL_FLAG_NORMAL)
                .orderByDesc(Orders::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantConfirmOrder(String orderNo, Long merchantId) {
        Orders order = getOrderByNo(orderNo);
        if (!merchantId.equals(order.getMerchantId())) {
            throw new ServiceException("无权操作该订单");
        }
        if (!STATUS_PENDING_MERCHANT_CONFIRM.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持商家确认");
        }
        if (!DELIVERY_TYPE_SELF_PICKUP.equals(order.getDeliveryType()) && !DELIVERY_TYPE_MERCHANT.equals(order.getDeliveryType())) {
            throw new ServiceException("当前配送类型不支持商家确认");
        }
        order.setMerchantAcceptStatus(MERCHANT_ACCEPT_ACCEPTED);
        order.setStatus(STATUS_PENDING_DELIVERY);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(new Date());
        ordersMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantRejectOrder(String orderNo, Long merchantId, String reason) {
        Orders order = getOrderByNo(orderNo);
        if (!merchantId.equals(order.getMerchantId())) {
            throw new ServiceException("无权操作该订单");
        }
        if (!STATUS_PENDING_MERCHANT_CONFIRM.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持商家拒单");
        }
        if (!DELIVERY_TYPE_MERCHANT.equals(order.getDeliveryType())) {
            throw new ServiceException("当前配送类型不支持商家拒单");
        }
        GrabOrderPool exists = grabOrderPoolMapper.selectOne(new LambdaQueryWrapper<GrabOrderPool>()
                .eq(GrabOrderPool::getOrderId, order.getId())
                .eq(GrabOrderPool::getDelFlag, DEL_FLAG_NORMAL)
                .last("limit 1"));
        if (exists != null) {
            throw new ServiceException("订单已进入抢单大厅");
        }
        Date now = new Date();
        order.setMerchantAcceptStatus(MERCHANT_ACCEPT_REJECTED);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        if (StringUtils.isNotEmpty(reason)) {
            order.setRemark(reason);
        }
        ordersMapper.updateById(order);

        GrabOrderPool pool = new GrabOrderPool();
        pool.setOrderId(order.getId());
        pool.setOrderNo(order.getOrderNo());
        pool.setExpireTime(new Date(System.currentTimeMillis() + 60L * 60L * 1000L));
        pool.setStatus(GRAB_STATUS_PENDING);
        pool.setCreateBy(SecurityUtils.getUsername());
        pool.setCreateTime(now);
        pool.setUpdateBy(SecurityUtils.getUsername());
        pool.setUpdateTime(now);
        pool.setDelFlag(DEL_FLAG_NORMAL);
        grabOrderPoolMapper.insert(pool);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grabOrder(String orderNo, Long deliveryUserId) {
        GrabOrderPool pool = getActiveGrabOrder(orderNo);
        Orders order = getOrderByNo(orderNo);
        if (!STATUS_PENDING_MERCHANT_CONFIRM.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持抢单");
        }
        if (!MERCHANT_ACCEPT_REJECTED.equals(order.getMerchantAcceptStatus())) {
            throw new ServiceException("当前订单未进入抢单大厅");
        }
        Date now = new Date();
        order.setDeliveryUserId(deliveryUserId);
        order.setDeliveryType(DELIVERY_TYPE_DELIVERY_USER);
        order.setStatus(STATUS_PENDING_DELIVERY);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        ordersMapper.updateById(order);

        pool.setStatus(GRAB_STATUS_GRABBED);
        pool.setUpdateBy(SecurityUtils.getUsername());
        pool.setUpdateTime(now);
        grabOrderPoolMapper.updateById(pool);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliveryCompleteOrder(String orderNo, Long deliveryUserId) {
        Orders order = getOrderByNo(orderNo);
        if (!deliveryUserId.equals(order.getDeliveryUserId())) {
            throw new ServiceException("无权操作该订单");
        }
        if (!STATUS_PENDING_DELIVERY.equals(order.getStatus()) && !STATUS_DELIVERING.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持完成配送");
        }
        if (!DELIVERY_TYPE_DELIVERY_USER.equals(order.getDeliveryType())) {
            throw new ServiceException("当前配送类型不支持配送员完结配送");
        }
        Date now = new Date();
        order.setStatus(STATUS_COMPLETED);
        order.setDeliveryTime(now);
        order.setCompleteTime(now);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
        publishCompletedEvent(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void serviceProviderDeliverOrder(String orderNo, Long serviceProviderId) {
        Orders order = getOrderByNo(orderNo);
        if (!serviceProviderId.equals(order.getServiceProviderId())) {
            throw new ServiceException("无权操作该订单");
        }
        if (!STATUS_PENDING_DELIVERY.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持开始配送");
        }
        if (!DELIVERY_TYPE_SERVICE_PROVIDER.equals(order.getDeliveryType())) {
            throw new ServiceException("当前配送类型不支持服务商配送");
        }
        Date now = new Date();
        order.setStatus(STATUS_DELIVERING);
        order.setDeliveryTime(now);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void serviceProviderCompleteOrder(String orderNo, Long serviceProviderId) {
        Orders order = getOrderByNo(orderNo);
        if (!serviceProviderId.equals(order.getServiceProviderId())) {
            throw new ServiceException("无权操作该订单");
        }
        if (!STATUS_DELIVERING.equals(order.getStatus()) && !STATUS_PENDING_DELIVERY.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持完成配送");
        }
        if (!DELIVERY_TYPE_SERVICE_PROVIDER.equals(order.getDeliveryType())) {
            throw new ServiceException("当前配送类型不支持服务商完结配送");
        }
        Date now = new Date();
        order.setStatus(STATUS_COMPLETED);
        order.setCompleteTime(now);
        order.setUpdateBy(SecurityUtils.getUsername());
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
        publishCompletedEvent(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(String orderNo, String operator) {
        Orders order = getOrderByNo(orderNo);
        if (order.getPayTime() == null) {
            throw new ServiceException("订单未支付，不能退款");
        }
        if (!STATUS_PENDING_MERCHANT_CONFIRM.equals(order.getStatus())
                && !STATUS_PENDING_DELIVERY.equals(order.getStatus())
                && !STATUS_DELIVERING.equals(order.getStatus())
                && !STATUS_COMPLETED.equals(order.getStatus())) {
            throw new ServiceException("当前订单状态不支持退款");
        }
        applyPaymentRefund(order, operator);
        restoreProductStock(order);
        Date now = new Date();
        order.setStatus(STATUS_REFUNDED);
        order.setRefundTime(now);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(String paymentNo, String paymentMethod, String receivableNo) {
        Orders order = getByPaymentNo(paymentNo);
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus())) {
            return;
        }
        Date now = new Date();
        order.setStatus(resolvePaidStatus(order));
        order.setPaymentMethod(paymentMethod);
        order.setPaymentReceivableNo(receivableNo);
        order.setPayTime(now);
        order.setUpdateBy("system");
        order.setUpdateTime(now);
        ordersMapper.updateById(order);
    }

    @Override
    public BigDecimal getPaymentTotal(String orderNo) {
        return getOrderByNo(orderNo).getTotalAmount();
    }

    private OrderItems buildOrderItem(OrderItemParam itemParam, Long merchantId) {
        if (itemParam == null || itemParam.getProductId() == null || itemParam.getQuantity() == null || itemParam.getQuantity() <= 0) {
            throw new ServiceException("订单商品参数不合法");
        }
        if (StringUtils.isEmpty(itemParam.getMallType())) {
            throw new ServiceException("商城类型不能为空");
        }
        ProductSnapshot snapshot = loadProductSnapshot(itemParam.getMallType(), itemParam.getProductId());
        validateProductMerchant(itemParam.getMallType(), itemParam.getProductId(), merchantId);
        if (snapshot.stock < itemParam.getQuantity()) {
            throw new ServiceException("商品库存不足：" + snapshot.name);
        }
        OrderItems item = new OrderItems();
        item.setProductId(itemParam.getProductId());
        item.setMallType(itemParam.getMallType());
        item.setProductName(snapshot.name);
        item.setProductPrice(snapshot.price);
        item.setQuantity(itemParam.getQuantity());
        item.setTotalPrice(snapshot.price.multiply(BigDecimal.valueOf(itemParam.getQuantity())));
        return item;
    }

    private BigDecimal resolveDeliveryFee(OrderItemParam itemParam) {
        ProductSnapshot snapshot = loadProductSnapshot(itemParam.getMallType(), itemParam.getProductId());
        if (itemParam.getQuantity() >= SERVICE_PROVIDER_THRESHOLD) {
            return snapshot.serviceProviderDeliveryFee == null ? BigDecimal.ZERO : snapshot.serviceProviderDeliveryFee;
        }
        return snapshot.deliveryFee == null ? BigDecimal.ZERO : snapshot.deliveryFee;
    }

    private ProductSnapshot loadProductSnapshot(String mallType, Long productId) {
        if ("platform".equals(mallType)) {
            ProductPlatform product = productPlatformMapper.selectById(productId);
            return requireProduct(product == null ? null : new ProductSnapshot(product.getName(), product.getPrice(), product.getStock(), product.getDeliveryFee(), product.getServiceProviderDeliveryFee(), product.getStatus(), null));
        }
        if ("member".equals(mallType)) {
            ProductMember product = productMemberMapper.selectById(productId);
            return requireProduct(product == null ? null : new ProductSnapshot(product.getName(), product.getPrice(), product.getStock(), product.getDeliveryFee(), product.getServiceProviderDeliveryFee(), product.getStatus(), product.getAuditStatus()));
        }
        if ("purchase".equals(mallType)) {
            ProductPurchase product = productPurchaseMapper.selectById(productId);
            return requireProduct(product == null ? null : new ProductSnapshot(product.getName(), product.getPrice(), product.getStock(), product.getDeliveryFee(), product.getServiceProviderDeliveryFee(), product.getStatus(), product.getAuditStatus()));
        }
        if ("team".equals(mallType)) {
            ProductTeam product = productTeamMapper.selectById(productId);
            return requireProduct(product == null ? null : new ProductSnapshot(product.getName(), product.getPrice(), product.getStock(), product.getDeliveryFee(), product.getServiceProviderDeliveryFee(), product.getStatus(), product.getAuditStatus()));
        }
        if ("exchange".equals(mallType)) {
            ProductExchange product = productExchangeMapper.selectById(productId);
            if (product == null) {
                throw new ServiceException("商品不存在");
            }
            throw new ServiceException("当前里程碑暂不支持兑换商城下单");
        }
        throw new ServiceException("不支持的商城类型");
    }

    private void validateMerchant(Long merchantId) {
        MerchantApplication application = merchantApplicationMapper.selectOne(new LambdaQueryWrapper<MerchantApplication>()
                .eq(MerchantApplication::getUserId, merchantId)
                .eq(MerchantApplication::getStatus, "approved")
                .last("limit 1"));
        if (application == null) {
            throw new ServiceException("商家不存在或未审核通过");
        }
    }

    private void validateDuplicateItems(List<OrderItemParam> items) {
        List<String> uniqueKeys = new ArrayList<>();
        for (OrderItemParam item : items) {
            if (item == null || item.getProductId() == null || StringUtils.isEmpty(item.getMallType())) {
                continue;
            }
            String key = item.getMallType() + "_" + item.getProductId();
            if (uniqueKeys.contains(key)) {
                throw new ServiceException("订单中存在重复商品，请调整购买数量后重试");
            }
            uniqueKeys.add(key);
        }
    }

    private void validateProductMerchant(String mallType, Long productId, Long merchantId) {
        if ("platform".equals(mallType)) {
            return;
        }
        if ("member".equals(mallType)) {
            ProductMember product = productMemberMapper.selectById(productId);
            if (product == null) {
                throw new ServiceException("商品不存在");
            }
            if (!merchantId.equals(product.getUploaderId())) {
                throw new ServiceException("商品不属于当前商家");
            }
            return;
        }
        if ("purchase".equals(mallType)) {
            ProductPurchase product = productPurchaseMapper.selectById(productId);
            if (product == null) {
                throw new ServiceException("商品不存在");
            }
            if (!merchantId.equals(product.getUploaderId())) {
                throw new ServiceException("商品不属于当前商家");
            }
            return;
        }
        if ("team".equals(mallType)) {
            ProductTeam product = productTeamMapper.selectById(productId);
            if (product == null) {
                throw new ServiceException("商品不存在");
            }
            if (!merchantId.equals(product.getUploaderId())) {
                throw new ServiceException("商品不属于当前商家");
            }
            return;
        }
        if ("exchange".equals(mallType)) {
            ProductExchange product = productExchangeMapper.selectById(productId);
            if (product == null) {
                throw new ServiceException("商品不存在");
            }
            if (!merchantId.equals(product.getMerchantId())) {
                throw new ServiceException("商品不属于当前商家");
            }
        }
    }

    private ProductSnapshot requireProduct(ProductSnapshot snapshot) {
        if (snapshot == null) {
            throw new ServiceException("商品不存在");
        }
        if (!"1".equals(snapshot.status)) {
            throw new ServiceException("商品已下架");
        }
        if (snapshot.auditStatus != null && !"approved".equals(snapshot.auditStatus)) {
            throw new ServiceException("商品未通过审核");
        }
        return snapshot;
    }

    private void deductProductStock(String mallType, Long productId, Integer quantity) {
        ProductSnapshot snapshot = loadProductSnapshot(mallType, productId);
        productService.updateProductStock(mallType, productId, snapshot.stock - quantity);
    }

    private void restoreProductStock(Orders order) {
        if (!shouldRestoreStock(order)) {
            return;
        }
        for (OrderItems item : selectOrderItems(order.getId())) {
            ProductSnapshot snapshot = loadProductSnapshot(item.getMallType(), item.getProductId());
            productService.updateProductStock(item.getMallType(), item.getProductId(), snapshot.stock + item.getQuantity());
        }
        order.setStockRestored(1);
    }

    private boolean shouldRestoreStock(Orders order) {
        return order.getStockRestored() == null || !Integer.valueOf(1).equals(order.getStockRestored());
    }

    private Long resolveAddressId(Long userId, int totalQuantity, String deliveryMode, Long addressId) {
        if (totalQuantity >= SERVICE_PROVIDER_THRESHOLD) {
            if (addressId == null) {
                throw new ServiceException("配送订单必须选择收货地址");
            }
            return checkAddress(userId, addressId).getId();
        }
        if (DELIVERY_MODE_PICKUP.equals(deliveryMode)) {
            return null;
        }
        if (!DELIVERY_MODE_DELIVERY.equals(deliveryMode)) {
            throw new ServiceException("配送方式不合法");
        }
        if (addressId == null) {
            throw new ServiceException("配送订单必须选择收货地址");
        }
        return checkAddress(userId, addressId).getId();
    }

    private String resolveDeliveryType(int totalQuantity, String deliveryMode) {
        if (totalQuantity >= SERVICE_PROVIDER_THRESHOLD) {
            return DELIVERY_TYPE_SERVICE_PROVIDER;
        }
        if (DELIVERY_MODE_PICKUP.equals(deliveryMode)) {
            return DELIVERY_TYPE_SELF_PICKUP;
        }
        if (DELIVERY_MODE_DELIVERY.equals(deliveryMode)) {
            return DELIVERY_TYPE_MERCHANT;
        }
        throw new ServiceException("配送方式不合法");
    }

    private Long resolveServiceProviderUserId(Long merchantId, int totalQuantity) {
        if (totalQuantity < SERVICE_PROVIDER_THRESHOLD) {
            return null;
        }
        Long serviceProviderUserId = sysUserService.getServiceProviderIdByMerchant(merchantId);
        if (serviceProviderUserId == null) {
            throw new ServiceException("商家未绑定服务商，暂不支持大额配送订单");
        }
        return serviceProviderUserId;
    }

    private UserAddress checkAddress(Long userId, Long addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null || !userId.equals(address.getUserId()) || !DEL_FLAG_NORMAL.equals(address.getDelFlag())) {
            throw new ServiceException("收货地址不存在");
        }
        return address;
    }

    private Orders getOrderByNo(String orderNo) {
        Orders order = ordersMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getOrderNo, orderNo)
                .eq(Orders::getDelFlag, DEL_FLAG_NORMAL)
                .last("limit 1"));
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        return order;
    }

    private GrabOrderPool getActiveGrabOrder(String orderNo) {
        GrabOrderPool pool = grabOrderPoolMapper.selectOne(new LambdaQueryWrapper<GrabOrderPool>()
                .eq(GrabOrderPool::getOrderNo, orderNo)
                .eq(GrabOrderPool::getStatus, GRAB_STATUS_PENDING)
                .eq(GrabOrderPool::getDelFlag, DEL_FLAG_NORMAL)
                .last("limit 1"));
        if (pool == null) {
            throw new ServiceException("抢单订单不存在或已被抢走");
        }
        if (pool.getExpireTime() != null && pool.getExpireTime().before(new Date())) {
            throw new ServiceException("抢单订单已过期");
        }
        return pool;
    }

    private Orders getByPaymentNo(String paymentNo) {
        if (StringUtils.isEmpty(paymentNo) || !paymentNo.startsWith(PAYMENT_PREFIX)) {
            throw new ServiceException("支付单号不合法");
        }
        return getOrderByNo(paymentNo.substring(PAYMENT_PREFIX.length()));
    }

    private List<OrderItems> selectOrderItems(Long orderId) {
        return orderItemsMapper.selectList(new LambdaQueryWrapper<OrderItems>()
                .eq(OrderItems::getOrderId, orderId)
                .eq(OrderItems::getDelFlag, DEL_FLAG_NORMAL)
                .orderByAsc(OrderItems::getId));
    }

    private String resolvePaidStatus(Orders order) {
        if (DELIVERY_TYPE_SERVICE_PROVIDER.equals(order.getDeliveryType())) {
            return STATUS_PENDING_DELIVERY;
        }
        return STATUS_PENDING_MERCHANT_CONFIRM;
    }

    private void publishCompletedEvent(Orders order) {
        if (Integer.valueOf(1).equals(order.getEventDistributed())) {
            return;
        }
        order.setEventDistributed(1);
        order.setUpdateTime(new Date());
        ordersMapper.updateById(order);
        applicationEventPublisher.publishEvent(new OrderCompletedEvent(order));
    }

    private void applyPaymentRefund(Orders order, String operator) {
        RefundLog refundLog = buildRefundLog(order, operator);
        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.paymentNameOf(order.getPaymentMethod());
        if (paymentMethodEnum == null) {
            throw new ServiceException("订单支付方式不支持退款");
        }
        Payment payment = SpringUtils.getBean(paymentMethodEnum.getPlugin());
        payment.refund(refundLog);
    }

    private RefundLog buildRefundLog(Orders order, String operator) {
        if (StringUtils.isEmpty(order.getPaymentMethod()) || StringUtils.isEmpty(order.getPaymentReceivableNo())) {
            throw new ServiceException("订单缺少支付流水信息，暂时无法发起原路退款");
        }
        return RefundLog.builder()
                .isRefund(false)
                .totalAmount(order.getTotalAmount().doubleValue())
                .payPrice(order.getTotalAmount().doubleValue())
                .memberId(String.valueOf(order.getUserId()))
                .paymentName(order.getPaymentMethod())
                .afterSaleNo("ORDER_REFUND_" + order.getOrderNo())
                .paymentReceivableNo(order.getPaymentReceivableNo())
                .outOrderNo("OR" + System.currentTimeMillis() + RandomUtil.randomNumbers(4))
                .orderSn(order.getOrderNo())
                .refundReason("管理员退款:" + operator)
                .build();
    }

    private String buildOrderNo() {
        try {
            return "WO" + SnowFlake.getIdStr();
        } catch (Exception e) {
            return "WO" + System.currentTimeMillis() + RandomUtil.randomNumbers(4);
        }
    }

    private static class ProductSnapshot {
        private final String name;
        private final BigDecimal price;
        private final Integer stock;
        private final BigDecimal deliveryFee;
        private final BigDecimal serviceProviderDeliveryFee;
        private final String status;
        private final String auditStatus;

        private ProductSnapshot(String name, BigDecimal price, Integer stock, BigDecimal deliveryFee,
                                BigDecimal serviceProviderDeliveryFee, String status, String auditStatus) {
            this.name = name;
            this.price = price;
            this.stock = stock == null ? 0 : stock;
            this.deliveryFee = deliveryFee;
            this.serviceProviderDeliveryFee = serviceProviderDeliveryFee;
            this.status = status;
            this.auditStatus = auditStatus;
        }
    }
}
