package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlu.common.enums.MallTypeEnum;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.ProductPermissionUtils;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.common.utils.StringUtils;
import com.youlu.system.domain.ProductExchange;
import com.youlu.system.domain.ProductMember;
import com.youlu.system.domain.ProductPlatform;
import com.youlu.system.domain.ProductPurchase;
import com.youlu.system.domain.ProductTeam;
import com.youlu.system.domain.vo.AuditProductQuery;
import com.youlu.system.domain.vo.AuditProductView;
import com.youlu.system.domain.vo.ProductSaveParam;
import com.youlu.system.domain.vo.ProductView;
import com.youlu.system.mapper.ProductExchangeMapper;
import com.youlu.system.mapper.ProductMemberMapper;
import com.youlu.system.mapper.ProductPlatformMapper;
import com.youlu.system.mapper.ProductPurchaseMapper;
import com.youlu.system.mapper.ProductTeamMapper;
import com.youlu.system.service.IProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

/**
 * 商品服务实现
 *
 * @author water
 */
@Service
public class ProductServiceImpl implements IProductService {

    private static final String STATUS_OFF = "0";
    private static final String STATUS_ON = "1";
    private static final String AUDIT_PENDING = "pending";
    private static final String AUDIT_APPROVED = "approved";
    private static final String AUDIT_REJECTED = "rejected";
    private static final String DEL_FLAG_NORMAL = "0";
    private static final String DEL_FLAG_DELETED = "2";

    @Autowired
    private ProductExchangeMapper productExchangeMapper;

    @Autowired
    private ProductPlatformMapper productPlatformMapper;

    @Autowired
    private ProductMemberMapper productMemberMapper;

    @Autowired
    private ProductPurchaseMapper productPurchaseMapper;

    @Autowired
    private ProductTeamMapper productTeamMapper;

    @Autowired
    private ProductPermissionUtils productPermissionUtils;

    @Override
    public List<ProductView> selectClientProductList(String mallType, String keyword) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        switch (mallTypeEnum) {
            case EXCHANGE:
                return convertList(productExchangeMapper.selectList(buildExchangeClientWrapper(keyword)), item -> toView(item, mallType));
            case PLATFORM:
                return convertList(productPlatformMapper.selectList(buildPlatformClientWrapper(keyword)), item -> toView(item, mallType));
            case MEMBER:
                return convertList(productMemberMapper.selectList(buildMemberClientWrapper(keyword)), item -> toView(item, mallType));
            case PURCHASE:
                return convertList(productPurchaseMapper.selectList(buildPurchaseClientWrapper(keyword)), item -> toView(item, mallType));
            case TEAM:
                return convertList(productTeamMapper.selectList(buildTeamClientWrapper(keyword)), item -> toView(item, mallType));
            default:
                return new ArrayList<>();
        }
    }

    @Override
    public ProductView selectClientProductDetail(String mallType, Long id) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = productExchangeMapper.selectOne(buildExchangeClientDetailWrapper(id));
                return exchange == null ? null : toView(exchange, mallType);
            case PLATFORM:
                ProductPlatform platform = productPlatformMapper.selectOne(buildPlatformClientDetailWrapper(id));
                return platform == null ? null : toView(platform, mallType);
            case MEMBER:
                ProductMember member = productMemberMapper.selectOne(buildMemberClientDetailWrapper(id));
                return member == null ? null : toView(member, mallType);
            case PURCHASE:
                ProductPurchase purchase = productPurchaseMapper.selectOne(buildPurchaseClientDetailWrapper(id));
                return purchase == null ? null : toView(purchase, mallType);
            case TEAM:
                ProductTeam team = productTeamMapper.selectOne(buildTeamClientDetailWrapper(id));
                return team == null ? null : toView(team, mallType);
            default:
                return null;
        }
    }

    @Override
    public List<ProductView> selectManageProductList(String mallType, String name, String status, String auditStatus) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        Long currentUserId = SecurityUtils.getUserId();
        boolean admin = productPermissionUtils.isAdmin();
        switch (mallTypeEnum) {
            case EXCHANGE:
                return convertList(productExchangeMapper.selectList(buildExchangeManageWrapper(name, status, auditStatus, admin, currentUserId)), item -> toView(item, mallType));
            case PLATFORM:
                return convertList(productPlatformMapper.selectList(buildPlatformManageWrapper(name, status)), item -> toView(item, mallType));
            case MEMBER:
                return convertList(productMemberMapper.selectList(buildMemberManageWrapper(name, status, auditStatus, admin, currentUserId)), item -> toView(item, mallType));
            case PURCHASE:
                return convertList(productPurchaseMapper.selectList(buildPurchaseManageWrapper(name, status, auditStatus, admin, currentUserId)), item -> toView(item, mallType));
            case TEAM:
                return convertList(productTeamMapper.selectList(buildTeamManageWrapper(name, status, auditStatus, admin, currentUserId)), item -> toView(item, mallType));
            default:
                return new ArrayList<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addProduct(String mallType, ProductSaveParam request) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        checkSaveRequest(mallTypeEnum, request);
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = SecurityUtils.getUsername();
        Date now = new Date();
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = new ProductExchange();
                exchange.setMerchantId(currentUserId);
                exchange.setName(request.getName());
                exchange.setExchangePoints(request.getExchangePoints());
                exchange.setStock(request.getStock());
                exchange.setImageUrl(request.getImageUrl());
                exchange.setDescription(request.getDescription());
                exchange.setRemark(request.getRemark());
                exchange.setStatus(STATUS_OFF);
                exchange.setAuditStatus(AUDIT_PENDING);
                exchange.setCreateBy(currentUserName);
                exchange.setCreateTime(now);
                exchange.setUpdateBy(currentUserName);
                exchange.setUpdateTime(now);
                exchange.setDelFlag(DEL_FLAG_NORMAL);
                productExchangeMapper.insert(exchange);
                return exchange.getId();
            case PLATFORM:
                ProductPlatform platform = new ProductPlatform();
                fillMoneyProduct(platform, request, currentUserName, now);
                productPlatformMapper.insert(platform);
                return platform.getId();
            case MEMBER:
                ProductMember member = new ProductMember();
                fillAuditProduct(member, request, currentUserName, now, currentUserId);
                productMemberMapper.insert(member);
                return member.getId();
            case PURCHASE:
                ProductPurchase purchase = new ProductPurchase();
                fillAuditProduct(purchase, request, currentUserName, now, currentUserId);
                productPurchaseMapper.insert(purchase);
                return purchase.getId();
            case TEAM:
                ProductTeam team = new ProductTeam();
                fillAuditProduct(team, request, currentUserName, now, currentUserId);
                productTeamMapper.insert(team);
                return team.getId();
            default:
                throw new ServiceException("不支持的商城类型");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProduct(String mallType, Long id, ProductSaveParam request) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        checkSaveRequest(mallTypeEnum, request);
        Date now = new Date();
        String currentUserName = SecurityUtils.getUsername();
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = getExchange(id);
                checkManagePermission(exchange.getMerchantId());
                exchange.setName(request.getName());
                exchange.setExchangePoints(request.getExchangePoints());
                exchange.setStock(request.getStock());
                exchange.setImageUrl(request.getImageUrl());
                exchange.setDescription(request.getDescription());
                exchange.setRemark(request.getRemark());
                exchange.setAuditStatus(AUDIT_PENDING);
                exchange.setStatus(STATUS_OFF);
                exchange.setAuditTime(null);
                exchange.setAuditBy(null);
                exchange.setRejectReason(null);
                exchange.setUpdateBy(currentUserName);
                exchange.setUpdateTime(now);
                productExchangeMapper.updateById(exchange);
                return;
            case PLATFORM:
                ProductPlatform platform = getPlatform(id);
                checkManagePermission(null);
                copyMoneyFields(platform, request);
                platform.setRemark(request.getRemark());
                platform.setUpdateBy(currentUserName);
                platform.setUpdateTime(now);
                productPlatformMapper.updateById(platform);
                return;
            case MEMBER:
                ProductMember member = getMember(id);
                checkManagePermission(member.getUploaderId());
                copyAuditMoneyFields(member, request, currentUserName, now);
                productMemberMapper.updateById(member);
                return;
            case PURCHASE:
                ProductPurchase purchase = getPurchase(id);
                checkManagePermission(purchase.getUploaderId());
                copyAuditMoneyFields(purchase, request, currentUserName, now);
                productPurchaseMapper.updateById(purchase);
                return;
            case TEAM:
                ProductTeam team = getTeam(id);
                checkManagePermission(team.getUploaderId());
                copyAuditMoneyFields(team, request, currentUserName, now);
                productTeamMapper.updateById(team);
                return;
            default:
                throw new ServiceException("不支持的商城类型");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(String mallType, Long id) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = getExchange(id);
                exchange.setDelFlag(DEL_FLAG_DELETED);
                productExchangeMapper.updateById(exchange);
                return;
            case PLATFORM:
                ProductPlatform platform = getPlatform(id);
                platform.setDelFlag(DEL_FLAG_DELETED);
                productPlatformMapper.updateById(platform);
                return;
            case MEMBER:
                ProductMember member = getMember(id);
                member.setDelFlag(DEL_FLAG_DELETED);
                productMemberMapper.updateById(member);
                return;
            case PURCHASE:
                ProductPurchase purchase = getPurchase(id);
                purchase.setDelFlag(DEL_FLAG_DELETED);
                productPurchaseMapper.updateById(purchase);
                return;
            case TEAM:
                ProductTeam team = getTeam(id);
                team.setDelFlag(DEL_FLAG_DELETED);
                productTeamMapper.updateById(team);
                return;
            default:
                throw new ServiceException("不支持的商城类型");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductStock(String mallType, Long id, Integer stock) {
        if (stock == null || stock < 0) {
            throw new ServiceException("库存数量不合法");
        }
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = getExchange(id);
                exchange.setStock(stock);
                productExchangeMapper.updateById(exchange);
                return;
            case PLATFORM:
                ProductPlatform platform = getPlatform(id);
                platform.setStock(stock);
                productPlatformMapper.updateById(platform);
                return;
            case MEMBER:
                ProductMember member = getMember(id);
                member.setStock(stock);
                productMemberMapper.updateById(member);
                return;
            case PURCHASE:
                ProductPurchase purchase = getPurchase(id);
                purchase.setStock(stock);
                productPurchaseMapper.updateById(purchase);
                return;
            case TEAM:
                ProductTeam team = getTeam(id);
                team.setStock(stock);
                productTeamMapper.updateById(team);
                return;
            default:
                throw new ServiceException("不支持的商城类型");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductStatus(String mallType, Long id, String status) {
        if (!STATUS_OFF.equals(status) && !STATUS_ON.equals(status)) {
            throw new ServiceException("商品状态不合法");
        }
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = getExchange(id);
                validateCanOnShelf(status, exchange.getAuditStatus());
                exchange.setStatus(status);
                productExchangeMapper.updateById(exchange);
                return;
            case PLATFORM:
                ProductPlatform platform = getPlatform(id);
                platform.setStatus(status);
                productPlatformMapper.updateById(platform);
                return;
            case MEMBER:
                ProductMember member = getMember(id);
                validateCanOnShelf(status, member.getAuditStatus());
                member.setStatus(status);
                productMemberMapper.updateById(member);
                return;
            case PURCHASE:
                ProductPurchase purchase = getPurchase(id);
                validateCanOnShelf(status, purchase.getAuditStatus());
                purchase.setStatus(status);
                productPurchaseMapper.updateById(purchase);
                return;
            case TEAM:
                ProductTeam team = getTeam(id);
                validateCanOnShelf(status, team.getAuditStatus());
                team.setStatus(status);
                productTeamMapper.updateById(team);
                return;
            default:
                throw new ServiceException("不支持的商城类型");
        }
    }

    @Override
    public List<AuditProductView> selectAuditProductList(AuditProductQuery query) {
        AuditProductQuery safeQuery = query == null ? new AuditProductQuery() : query;
        List<AuditProductView> result = new ArrayList<>();
        if (shouldIncludeMall(safeQuery.getMallType(), MallTypeEnum.EXCHANGE)) {
            result.addAll(convertList(productExchangeMapper.selectList(buildExchangeAuditWrapper(safeQuery)), item -> toAuditView(item, MallTypeEnum.EXCHANGE.getCode())));
        }
        if (shouldIncludeMall(safeQuery.getMallType(), MallTypeEnum.MEMBER)) {
            result.addAll(convertList(productMemberMapper.selectList(buildMemberAuditWrapper(safeQuery)), item -> toAuditView(item, MallTypeEnum.MEMBER.getCode())));
        }
        if (shouldIncludeMall(safeQuery.getMallType(), MallTypeEnum.PURCHASE)) {
            result.addAll(convertList(productPurchaseMapper.selectList(buildPurchaseAuditWrapper(safeQuery)), item -> toAuditView(item, MallTypeEnum.PURCHASE.getCode())));
        }
        if (shouldIncludeMall(safeQuery.getMallType(), MallTypeEnum.TEAM)) {
            result.addAll(convertList(productTeamMapper.selectList(buildTeamAuditWrapper(safeQuery)), item -> toAuditView(item, MallTypeEnum.TEAM.getCode())));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveProduct(String mallType, Long id, String auditBy) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        Date now = new Date();
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = getExchange(id);
                applyAuditResult(exchange, auditBy, now, true, null);
                productExchangeMapper.updateById(exchange);
                return;
            case MEMBER:
                ProductMember member = getMember(id);
                applyAuditResult(member, auditBy, now, true, null);
                productMemberMapper.updateById(member);
                return;
            case PURCHASE:
                ProductPurchase purchase = getPurchase(id);
                applyAuditResult(purchase, auditBy, now, true, null);
                productPurchaseMapper.updateById(purchase);
                return;
            case TEAM:
                ProductTeam team = getTeam(id);
                applyAuditResult(team, auditBy, now, true, null);
                productTeamMapper.updateById(team);
                return;
            default:
                throw new ServiceException("该商城无需审核");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectProduct(String mallType, Long id, String rejectReason, String auditBy) {
        MallTypeEnum mallTypeEnum = checkMallType(mallType);
        Date now = new Date();
        switch (mallTypeEnum) {
            case EXCHANGE:
                ProductExchange exchange = getExchange(id);
                applyAuditResult(exchange, auditBy, now, false, rejectReason);
                productExchangeMapper.updateById(exchange);
                return;
            case MEMBER:
                ProductMember member = getMember(id);
                applyAuditResult(member, auditBy, now, false, rejectReason);
                productMemberMapper.updateById(member);
                return;
            case PURCHASE:
                ProductPurchase purchase = getPurchase(id);
                applyAuditResult(purchase, auditBy, now, false, rejectReason);
                productPurchaseMapper.updateById(purchase);
                return;
            case TEAM:
                ProductTeam team = getTeam(id);
                applyAuditResult(team, auditBy, now, false, rejectReason);
                productTeamMapper.updateById(team);
                return;
            default:
                throw new ServiceException("该商城无需审核");
        }
    }

    private MallTypeEnum checkMallType(String mallType) {
        MallTypeEnum mallTypeEnum = MallTypeEnum.fromCode(mallType);
        if (mallTypeEnum == null) {
            throw new ServiceException("商城类型不合法");
        }
        return mallTypeEnum;
    }

    private boolean shouldIncludeMall(String queryMallType, MallTypeEnum currentMallType) {
        return StringUtils.isEmpty(queryMallType) || currentMallType.getCode().equals(queryMallType);
    }

    private void checkSaveRequest(MallTypeEnum mallTypeEnum, ProductSaveParam request) {
        if (request == null) {
            throw new ServiceException("请求参数不能为空");
        }
        if (StringUtils.isEmpty(request.getName())) {
            throw new ServiceException("商品名称不能为空");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new ServiceException("库存数量不合法");
        }
        if (mallTypeEnum.isExchangeMall()) {
            if (request.getExchangePoints() == null || request.getExchangePoints() <= 0) {
                throw new ServiceException("兑换所需星火值不合法");
            }
            return;
        }
        if (request.getPrice() == null || request.getPrice().doubleValue() < 0) {
            throw new ServiceException("商品价格不合法");
        }
        if (request.getDeliveryFee() == null || request.getDeliveryFee().doubleValue() < 0) {
            throw new ServiceException("配送费不合法");
        }
        if (request.getServiceProviderDeliveryFee() == null || request.getServiceProviderDeliveryFee().doubleValue() < 0) {
            throw new ServiceException("服务商配送费不合法");
        }
        if (request.getStorageFee() == null || request.getStorageFee().doubleValue() < 0) {
            throw new ServiceException("仓储费不合法");
        }
    }

    private void validateCanOnShelf(String status, String auditStatus) {
        if (STATUS_ON.equals(status) && !AUDIT_APPROVED.equals(auditStatus)) {
            throw new ServiceException("商品未审核通过，不能上架");
        }
    }

    private void fillMoneyProduct(ProductPlatform product, ProductSaveParam request, String currentUserName, Date now) {
        copyMoneyFields(product, request);
        product.setRemark(request.getRemark());
        product.setStatus(STATUS_OFF);
        product.setCreateBy(currentUserName);
        product.setCreateTime(now);
        product.setUpdateBy(currentUserName);
        product.setUpdateTime(now);
        product.setDelFlag(DEL_FLAG_NORMAL);
    }

    private void fillAuditProduct(ProductMember product, ProductSaveParam request, String currentUserName, Date now, Long currentUserId) {
        copyAuditMoneyFields(product, request, currentUserName, now);
        product.setUploaderId(currentUserId);
    }

    private void fillAuditProduct(ProductPurchase product, ProductSaveParam request, String currentUserName, Date now, Long currentUserId) {
        copyAuditMoneyFields(product, request, currentUserName, now);
        product.setUploaderId(currentUserId);
    }

    private void fillAuditProduct(ProductTeam product, ProductSaveParam request, String currentUserName, Date now, Long currentUserId) {
        copyAuditMoneyFields(product, request, currentUserName, now);
        product.setUploaderId(currentUserId);
    }

    private void copyMoneyFields(ProductPlatform product, ProductSaveParam request) {
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDeliveryFee(request.getDeliveryFee());
        product.setServiceProviderDeliveryFee(request.getServiceProviderDeliveryFee());
        product.setStorageFee(request.getStorageFee());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setDescription(request.getDescription());
    }

    private void copyAuditMoneyFields(ProductMember product, ProductSaveParam request, String currentUserName, Date now) {
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDeliveryFee(request.getDeliveryFee());
        product.setServiceProviderDeliveryFee(request.getServiceProviderDeliveryFee());
        product.setStorageFee(request.getStorageFee());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setDescription(request.getDescription());
        product.setRemark(request.getRemark());
        product.setStatus(STATUS_OFF);
        product.setAuditStatus(AUDIT_PENDING);
        product.setAuditTime(null);
        product.setAuditBy(null);
        product.setRejectReason(null);
        product.setUpdateBy(currentUserName);
        product.setUpdateTime(now);
        if (product.getCreateTime() == null) {
            product.setCreateBy(currentUserName);
            product.setCreateTime(now);
            product.setDelFlag(DEL_FLAG_NORMAL);
            product.setUploaderRole(resolveUploaderRole());
        }
    }

    private void copyAuditMoneyFields(ProductPurchase product, ProductSaveParam request, String currentUserName, Date now) {
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDeliveryFee(request.getDeliveryFee());
        product.setServiceProviderDeliveryFee(request.getServiceProviderDeliveryFee());
        product.setStorageFee(request.getStorageFee());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setDescription(request.getDescription());
        product.setRemark(request.getRemark());
        product.setStatus(STATUS_OFF);
        product.setAuditStatus(AUDIT_PENDING);
        product.setAuditTime(null);
        product.setAuditBy(null);
        product.setRejectReason(null);
        product.setUpdateBy(currentUserName);
        product.setUpdateTime(now);
        if (product.getCreateTime() == null) {
            product.setCreateBy(currentUserName);
            product.setCreateTime(now);
            product.setDelFlag(DEL_FLAG_NORMAL);
            product.setUploaderRole(resolveUploaderRole());
        }
    }

    private void copyAuditMoneyFields(ProductTeam product, ProductSaveParam request, String currentUserName, Date now) {
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDeliveryFee(request.getDeliveryFee());
        product.setServiceProviderDeliveryFee(request.getServiceProviderDeliveryFee());
        product.setStorageFee(request.getStorageFee());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setDescription(request.getDescription());
        product.setRemark(request.getRemark());
        product.setStatus(STATUS_OFF);
        product.setAuditStatus(AUDIT_PENDING);
        product.setAuditTime(null);
        product.setAuditBy(null);
        product.setRejectReason(null);
        product.setUpdateBy(currentUserName);
        product.setUpdateTime(now);
        if (product.getCreateTime() == null) {
            product.setCreateBy(currentUserName);
            product.setCreateTime(now);
            product.setDelFlag(DEL_FLAG_NORMAL);
            product.setUploaderRole(resolveUploaderRole());
        }
    }

    private String resolveUploaderRole() {
        if (SecurityUtils.hasRole("director")) {
            return "director";
        }
        if (SecurityUtils.hasRole("manager")) {
            return "manager";
        }
        if (SecurityUtils.hasRole("promoter")) {
            return "promoter";
        }
        if (SecurityUtils.hasRole("merchant")) {
            return "merchant";
        }
        if (SecurityUtils.hasRole("vip")) {
            return "member";
        }
        return "platform";
    }

    private void checkManagePermission(Long ownerUserId) {
        if (!productPermissionUtils.canManageOwnProduct(ownerUserId)) {
            throw new ServiceException("无权限操作该商品");
        }
    }

    private <S, T> List<T> convertList(List<S> sourceList, Function<S, T> converter) {
        List<T> result = new ArrayList<>();
        for (S item : sourceList) {
            result.add(converter.apply(item));
        }
        return result;
    }

    private ProductExchange getExchange(Long id) {
        ProductExchange entity = productExchangeMapper.selectById(id);
        if (entity == null || DEL_FLAG_DELETED.equals(entity.getDelFlag())) {
            throw new ServiceException("商品不存在");
        }
        return entity;
    }

    private ProductPlatform getPlatform(Long id) {
        ProductPlatform entity = productPlatformMapper.selectById(id);
        if (entity == null || DEL_FLAG_DELETED.equals(entity.getDelFlag())) {
            throw new ServiceException("商品不存在");
        }
        return entity;
    }

    private ProductMember getMember(Long id) {
        ProductMember entity = productMemberMapper.selectById(id);
        if (entity == null || DEL_FLAG_DELETED.equals(entity.getDelFlag())) {
            throw new ServiceException("商品不存在");
        }
        return entity;
    }

    private ProductPurchase getPurchase(Long id) {
        ProductPurchase entity = productPurchaseMapper.selectById(id);
        if (entity == null || DEL_FLAG_DELETED.equals(entity.getDelFlag())) {
            throw new ServiceException("商品不存在");
        }
        return entity;
    }

    private ProductTeam getTeam(Long id) {
        ProductTeam entity = productTeamMapper.selectById(id);
        if (entity == null || DEL_FLAG_DELETED.equals(entity.getDelFlag())) {
            throw new ServiceException("商品不存在");
        }
        return entity;
    }

    private LambdaQueryWrapper<ProductExchange> buildExchangeClientWrapper(String keyword) {
        LambdaQueryWrapper<ProductExchange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductExchange::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductExchange::getStatus, STATUS_ON)
                .eq(ProductExchange::getAuditStatus, AUDIT_APPROVED)
                .like(StringUtils.isNotEmpty(keyword), ProductExchange::getName, keyword)
                .orderByDesc(ProductExchange::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductExchange> buildExchangeClientDetailWrapper(Long id) {
        return buildExchangeClientWrapper(null).eq(ProductExchange::getId, id);
    }

    private LambdaQueryWrapper<ProductPlatform> buildPlatformClientWrapper(String keyword) {
        LambdaQueryWrapper<ProductPlatform> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductPlatform::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductPlatform::getStatus, STATUS_ON)
                .like(StringUtils.isNotEmpty(keyword), ProductPlatform::getName, keyword)
                .orderByDesc(ProductPlatform::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductPlatform> buildPlatformClientDetailWrapper(Long id) {
        return buildPlatformClientWrapper(null).eq(ProductPlatform::getId, id);
    }

    private LambdaQueryWrapper<ProductMember> buildMemberClientWrapper(String keyword) {
        LambdaQueryWrapper<ProductMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductMember::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductMember::getStatus, STATUS_ON)
                .eq(ProductMember::getAuditStatus, AUDIT_APPROVED)
                .like(StringUtils.isNotEmpty(keyword), ProductMember::getName, keyword)
                .orderByDesc(ProductMember::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductMember> buildMemberClientDetailWrapper(Long id) {
        return buildMemberClientWrapper(null).eq(ProductMember::getId, id);
    }

    private LambdaQueryWrapper<ProductPurchase> buildPurchaseClientWrapper(String keyword) {
        LambdaQueryWrapper<ProductPurchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductPurchase::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductPurchase::getStatus, STATUS_ON)
                .eq(ProductPurchase::getAuditStatus, AUDIT_APPROVED)
                .like(StringUtils.isNotEmpty(keyword), ProductPurchase::getName, keyword)
                .orderByDesc(ProductPurchase::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductPurchase> buildPurchaseClientDetailWrapper(Long id) {
        return buildPurchaseClientWrapper(null).eq(ProductPurchase::getId, id);
    }

    private LambdaQueryWrapper<ProductTeam> buildTeamClientWrapper(String keyword) {
        LambdaQueryWrapper<ProductTeam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductTeam::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductTeam::getStatus, STATUS_ON)
                .eq(ProductTeam::getAuditStatus, AUDIT_APPROVED)
                .like(StringUtils.isNotEmpty(keyword), ProductTeam::getName, keyword)
                .orderByDesc(ProductTeam::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductTeam> buildTeamClientDetailWrapper(Long id) {
        return buildTeamClientWrapper(null).eq(ProductTeam::getId, id);
    }

    private LambdaQueryWrapper<ProductExchange> buildExchangeManageWrapper(String name, String status, String auditStatus, boolean admin, Long currentUserId) {
        LambdaQueryWrapper<ProductExchange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductExchange::getDelFlag, DEL_FLAG_NORMAL)
                .like(StringUtils.isNotEmpty(name), ProductExchange::getName, name)
                .eq(StringUtils.isNotEmpty(status), ProductExchange::getStatus, status)
                .eq(StringUtils.isNotEmpty(auditStatus), ProductExchange::getAuditStatus, auditStatus)
                .eq(!admin, ProductExchange::getMerchantId, currentUserId)
                .orderByDesc(ProductExchange::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductPlatform> buildPlatformManageWrapper(String name, String status) {
        LambdaQueryWrapper<ProductPlatform> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductPlatform::getDelFlag, DEL_FLAG_NORMAL)
                .like(StringUtils.isNotEmpty(name), ProductPlatform::getName, name)
                .eq(StringUtils.isNotEmpty(status), ProductPlatform::getStatus, status)
                .orderByDesc(ProductPlatform::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductMember> buildMemberManageWrapper(String name, String status, String auditStatus, boolean admin, Long currentUserId) {
        LambdaQueryWrapper<ProductMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductMember::getDelFlag, DEL_FLAG_NORMAL)
                .like(StringUtils.isNotEmpty(name), ProductMember::getName, name)
                .eq(StringUtils.isNotEmpty(status), ProductMember::getStatus, status)
                .eq(StringUtils.isNotEmpty(auditStatus), ProductMember::getAuditStatus, auditStatus)
                .eq(!admin, ProductMember::getUploaderId, currentUserId)
                .orderByDesc(ProductMember::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductPurchase> buildPurchaseManageWrapper(String name, String status, String auditStatus, boolean admin, Long currentUserId) {
        LambdaQueryWrapper<ProductPurchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductPurchase::getDelFlag, DEL_FLAG_NORMAL)
                .like(StringUtils.isNotEmpty(name), ProductPurchase::getName, name)
                .eq(StringUtils.isNotEmpty(status), ProductPurchase::getStatus, status)
                .eq(StringUtils.isNotEmpty(auditStatus), ProductPurchase::getAuditStatus, auditStatus)
                .eq(!admin, ProductPurchase::getUploaderId, currentUserId)
                .orderByDesc(ProductPurchase::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductTeam> buildTeamManageWrapper(String name, String status, String auditStatus, boolean admin, Long currentUserId) {
        LambdaQueryWrapper<ProductTeam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductTeam::getDelFlag, DEL_FLAG_NORMAL)
                .like(StringUtils.isNotEmpty(name), ProductTeam::getName, name)
                .eq(StringUtils.isNotEmpty(status), ProductTeam::getStatus, status)
                .eq(StringUtils.isNotEmpty(auditStatus), ProductTeam::getAuditStatus, auditStatus)
                .eq(!admin, ProductTeam::getUploaderId, currentUserId)
                .orderByDesc(ProductTeam::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductExchange> buildExchangeAuditWrapper(AuditProductQuery query) {
        LambdaQueryWrapper<ProductExchange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductExchange::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductExchange::getAuditStatus, StringUtils.isEmpty(query.getAuditStatus()) ? AUDIT_PENDING : query.getAuditStatus())
                .like(StringUtils.isNotEmpty(query.getName()), ProductExchange::getName, query.getName())
                .like(StringUtils.isNotEmpty(query.getCreateBy()), ProductExchange::getCreateBy, query.getCreateBy())
                .orderByDesc(ProductExchange::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductMember> buildMemberAuditWrapper(AuditProductQuery query) {
        LambdaQueryWrapper<ProductMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductMember::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductMember::getAuditStatus, StringUtils.isEmpty(query.getAuditStatus()) ? AUDIT_PENDING : query.getAuditStatus())
                .like(StringUtils.isNotEmpty(query.getName()), ProductMember::getName, query.getName())
                .like(StringUtils.isNotEmpty(query.getCreateBy()), ProductMember::getCreateBy, query.getCreateBy())
                .orderByDesc(ProductMember::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductPurchase> buildPurchaseAuditWrapper(AuditProductQuery query) {
        LambdaQueryWrapper<ProductPurchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductPurchase::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductPurchase::getAuditStatus, StringUtils.isEmpty(query.getAuditStatus()) ? AUDIT_PENDING : query.getAuditStatus())
                .like(StringUtils.isNotEmpty(query.getName()), ProductPurchase::getName, query.getName())
                .like(StringUtils.isNotEmpty(query.getCreateBy()), ProductPurchase::getCreateBy, query.getCreateBy())
                .orderByDesc(ProductPurchase::getCreateTime);
        return wrapper;
    }

    private LambdaQueryWrapper<ProductTeam> buildTeamAuditWrapper(AuditProductQuery query) {
        LambdaQueryWrapper<ProductTeam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductTeam::getDelFlag, DEL_FLAG_NORMAL)
                .eq(ProductTeam::getAuditStatus, StringUtils.isEmpty(query.getAuditStatus()) ? AUDIT_PENDING : query.getAuditStatus())
                .like(StringUtils.isNotEmpty(query.getName()), ProductTeam::getName, query.getName())
                .like(StringUtils.isNotEmpty(query.getCreateBy()), ProductTeam::getCreateBy, query.getCreateBy())
                .orderByDesc(ProductTeam::getCreateTime);
        return wrapper;
    }

    private void applyAuditResult(ProductExchange product, String auditBy, Date auditTime, boolean approved, String rejectReason) {
        product.setAuditStatus(approved ? AUDIT_APPROVED : AUDIT_REJECTED);
        product.setStatus(approved ? STATUS_ON : STATUS_OFF);
        product.setAuditBy(auditBy);
        product.setAuditTime(auditTime);
        product.setRejectReason(approved ? null : rejectReason);
    }

    private void applyAuditResult(ProductMember product, String auditBy, Date auditTime, boolean approved, String rejectReason) {
        product.setAuditStatus(approved ? AUDIT_APPROVED : AUDIT_REJECTED);
        product.setStatus(approved ? STATUS_ON : STATUS_OFF);
        product.setAuditBy(auditBy);
        product.setAuditTime(auditTime);
        product.setRejectReason(approved ? null : rejectReason);
    }

    private void applyAuditResult(ProductPurchase product, String auditBy, Date auditTime, boolean approved, String rejectReason) {
        product.setAuditStatus(approved ? AUDIT_APPROVED : AUDIT_REJECTED);
        product.setStatus(approved ? STATUS_ON : STATUS_OFF);
        product.setAuditBy(auditBy);
        product.setAuditTime(auditTime);
        product.setRejectReason(approved ? null : rejectReason);
    }

    private void applyAuditResult(ProductTeam product, String auditBy, Date auditTime, boolean approved, String rejectReason) {
        product.setAuditStatus(approved ? AUDIT_APPROVED : AUDIT_REJECTED);
        product.setStatus(approved ? STATUS_ON : STATUS_OFF);
        product.setAuditBy(auditBy);
        product.setAuditTime(auditTime);
        product.setRejectReason(approved ? null : rejectReason);
    }

    private ProductView toView(ProductExchange source, String mallType) {
        ProductView target = new ProductView();
        BeanUtils.copyProperties(source, target);
        target.setMallType(mallType);
        return target;
    }

    private ProductView toView(ProductPlatform source, String mallType) {
        ProductView target = new ProductView();
        BeanUtils.copyProperties(source, target);
        target.setMallType(mallType);
        return target;
    }

    private ProductView toView(ProductMember source, String mallType) {
        ProductView target = new ProductView();
        BeanUtils.copyProperties(source, target);
        target.setMallType(mallType);
        return target;
    }

    private ProductView toView(ProductPurchase source, String mallType) {
        ProductView target = new ProductView();
        BeanUtils.copyProperties(source, target);
        target.setMallType(mallType);
        return target;
    }

    private ProductView toView(ProductTeam source, String mallType) {
        ProductView target = new ProductView();
        BeanUtils.copyProperties(source, target);
        target.setMallType(mallType);
        return target;
    }

    private AuditProductView toAuditView(ProductExchange source, String mallType) {
        AuditProductView target = new AuditProductView();
        target.setMallType(mallType);
        target.setId(source.getId());
        target.setName(source.getName());
        target.setAuditStatus(source.getAuditStatus());
        target.setCreateBy(source.getCreateBy());
        target.setCreateTime(source.getCreateTime());
        return target;
    }

    private AuditProductView toAuditView(ProductMember source, String mallType) {
        AuditProductView target = new AuditProductView();
        target.setMallType(mallType);
        target.setId(source.getId());
        target.setName(source.getName());
        target.setAuditStatus(source.getAuditStatus());
        target.setCreateBy(source.getCreateBy());
        target.setCreateTime(source.getCreateTime());
        return target;
    }

    private AuditProductView toAuditView(ProductPurchase source, String mallType) {
        AuditProductView target = new AuditProductView();
        target.setMallType(mallType);
        target.setId(source.getId());
        target.setName(source.getName());
        target.setAuditStatus(source.getAuditStatus());
        target.setCreateBy(source.getCreateBy());
        target.setCreateTime(source.getCreateTime());
        return target;
    }

    private AuditProductView toAuditView(ProductTeam source, String mallType) {
        AuditProductView target = new AuditProductView();
        target.setMallType(mallType);
        target.setId(source.getId());
        target.setName(source.getName());
        target.setAuditStatus(source.getAuditStatus());
        target.setCreateBy(source.getCreateBy());
        target.setCreateTime(source.getCreateTime());
        return target;
    }
}
