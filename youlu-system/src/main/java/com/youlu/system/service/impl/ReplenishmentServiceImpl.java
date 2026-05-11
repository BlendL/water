package com.youlu.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.core.domain.entity.SysUser;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.MerchantApplication;
import com.youlu.system.domain.ProductExchange;
import com.youlu.system.domain.ReplenishmentRequests;
import com.youlu.system.mapper.MerchantApplicationMapper;
import com.youlu.system.mapper.ProductExchangeMapper;
import com.youlu.system.mapper.SysUserMapper;
import com.youlu.system.mapper.ReplenishmentRequestsMapper;
import com.youlu.system.service.IReplenishmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 补货服务实现
 * <p>
 * 商家→服务商补货：服务商确认后，服务商库存扣减、商家库存增加，服务商获得服务商配送费。
 * 服务商→平台补货：管理员审核通过后，平台库存扣减、服务商库存增加，服务商获得仓储费。
 * </p>
 *
 * @author water
 */
@Service
public class ReplenishmentServiceImpl extends ServiceImpl<ReplenishmentRequestsMapper, ReplenishmentRequests>
        implements IReplenishmentService {

    private static final Logger log = LoggerFactory.getLogger(ReplenishmentServiceImpl.class);

    @Autowired
    private ProductExchangeMapper productExchangeMapper;

    @Autowired
    private MerchantApplicationMapper merchantApplicationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ReplenishmentRequestsMapper replenishmentRequestsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyMerchantReplenish(Long merchantId, Long productId, Integer quantity) {
        // 校验商家已审核通过且已绑定服务商
        LambdaQueryWrapper<MerchantApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantApplication::getUserId, merchantId)
                .eq(MerchantApplication::getStatus, "approved");
        MerchantApplication merchantApp = merchantApplicationMapper.selectOne(wrapper);
        if (merchantApp == null) {
            throw new ServiceException("商家未审核通过");
        }
        Long serviceProviderId = merchantApp.getServiceProviderId();
        if (serviceProviderId == null) {
            throw new ServiceException("商家未绑定服务商");
        }

        // 校验商品属于该商家且已上架
        ProductExchange product = productExchangeMapper.selectById(productId);
        if (product == null || !"1".equals(product.getStatus()) || !"approved".equals(product.getAuditStatus())) {
            throw new ServiceException("商品不可用");
        }
        if (!merchantId.equals(product.getMerchantId())) {
            throw new ServiceException("只能补货自己上架的商品");
        }

        // 校验服务商是否有该商品且库存充足（通过商品名称匹配）
        ProductExchange spProduct = findProductByNameForMerchant(
                serviceProviderId, product.getName());
        if (spProduct == null || spProduct.getStock() < quantity) {
            throw new ServiceException("服务商库存不足");
        }

        // 计算费用（服务商配送费 × 数量）
        BigDecimal feeRate = product.getServiceProviderDeliveryFee() != null
                ? product.getServiceProviderDeliveryFee() : BigDecimal.ZERO;
        BigDecimal totalFee = feeRate.multiply(BigDecimal.valueOf(quantity));

        // 创建补货申请
        ReplenishmentRequests request = new ReplenishmentRequests();
        request.setType("merchant_to_service_provider");
        request.setRequesterId(merchantId);
        request.setReceiverId(serviceProviderId);
        request.setProductId(product.getId());
        request.setProductName(product.getName());
        request.setQuantity(quantity);
        request.setFeeRate(feeRate);
        request.setTotalFee(totalFee);
        request.setStatus("pending");
        request.setDelFlag("0");
        save(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveMerchantReplenish(Long requestId, Long serviceProviderId) {
        ReplenishmentRequests request = getById(requestId);
        if (request == null || !"pending".equals(request.getStatus())) {
            throw new ServiceException("补货申请不存在或已处理");
        }
        if (!request.getReceiverId().equals(serviceProviderId)) {
            throw new ServiceException("无权处理该申请");
        }

        // 获取商家的商品记录（原始商品）
        ProductExchange merchantProduct = productExchangeMapper.selectById(request.getProductId());
        if (merchantProduct == null) {
            throw new ServiceException("商品不存在");
        }

        // 获取服务商的商品记录
        ProductExchange spProduct = findProductByNameForMerchant(
                serviceProviderId, merchantProduct.getName());
        if (spProduct == null) {
            throw new ServiceException("服务商无此商品记录");
        }
        if (spProduct.getStock() < request.getQuantity()) {
            throw new ServiceException("服务商库存不足");
        }

        // 扣减服务商库存
        spProduct.setStock(spProduct.getStock() - request.getQuantity());
        spProduct.setUpdateBy(SecurityUtils.getUsername());
        spProduct.setUpdateTime(new Date());
        productExchangeMapper.updateById(spProduct);

        // 增加商家库存
        merchantProduct.setStock(merchantProduct.getStock() + request.getQuantity());
        merchantProduct.setUpdateBy(SecurityUtils.getUsername());
        merchantProduct.setUpdateTime(new Date());
        productExchangeMapper.updateById(merchantProduct);

        // 服务商获得配送费收入（入账人民币余额）
        if (request.getTotalFee().compareTo(BigDecimal.ZERO) > 0) {
            sysUserMapper.increaseBalance(serviceProviderId, request.getTotalFee());
        }

        // 更新申请状态为已完成
        request.setStatus("completed");
        request.setCompleteTime(new Date());
        request.setUpdateBy(SecurityUtils.getUsername());
        request.setUpdateTime(new Date());
        updateById(request);

        log.info("商家补货完成，申请ID：{}，服务商获得配送费：{}", requestId, request.getTotalFee());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyServiceProviderReplenish(Long serviceProviderId, Long productId, Integer quantity) {
        // 校验平台商品（merchantId=0）
        ProductExchange platformProduct = productExchangeMapper.selectById(productId);
        if (platformProduct == null || !"1".equals(platformProduct.getStatus())) {
            throw new ServiceException("平台商品不可用");
        }
        if (platformProduct.getMerchantId() == null || platformProduct.getMerchantId() != 0) {
            throw new ServiceException("只能向平台申请补货平台商品");
        }
        if (platformProduct.getStock() < quantity) {
            throw new ServiceException("平台库存不足");
        }

        // 计算费用（仓储费 × 数量）
        BigDecimal feeRate = platformProduct.getStorageFee() != null
                ? platformProduct.getStorageFee() : BigDecimal.ZERO;
        BigDecimal totalFee = feeRate.multiply(BigDecimal.valueOf(quantity));

        // 创建补货申请
        ReplenishmentRequests request = new ReplenishmentRequests();
        request.setType("service_provider_to_platform");
        request.setRequesterId(serviceProviderId);
        request.setReceiverId(0L);
        request.setProductId(platformProduct.getId());
        request.setProductName(platformProduct.getName());
        request.setQuantity(quantity);
        request.setFeeRate(feeRate);
        request.setTotalFee(totalFee);
        request.setStatus("pending");
        request.setDelFlag("0");
        save(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditServiceProviderReplenish(Long requestId, boolean approved, String rejectReason) {
        ReplenishmentRequests request = getById(requestId);
        if (request == null || !"pending".equals(request.getStatus())) {
            throw new ServiceException("申请不存在或已处理");
        }
        if (!"service_provider_to_platform".equals(request.getType())) {
            throw new ServiceException("无效申请类型");
        }

        if (approved) {
            // 平台商品库存减少
            ProductExchange platformProduct = productExchangeMapper.selectById(request.getProductId());
            if (platformProduct == null) {
                throw new ServiceException("平台商品不存在");
            }
            if (platformProduct.getStock() < request.getQuantity()) {
                throw new ServiceException("平台库存不足");
            }
            platformProduct.setStock(platformProduct.getStock() - request.getQuantity());
            platformProduct.setUpdateBy(SecurityUtils.getUsername());
            platformProduct.setUpdateTime(new Date());
            productExchangeMapper.updateById(platformProduct);

            // 服务商商品库存增加（查找或创建）
            Long serviceProviderId = request.getRequesterId();
            ProductExchange spProduct = findProductByNameForMerchant(
                    serviceProviderId, platformProduct.getName());
            if (spProduct == null) {
                // 服务商没有该商品记录，新建
                spProduct = new ProductExchange();
                spProduct.setMerchantId(serviceProviderId);
                spProduct.setName(platformProduct.getName());
                spProduct.setExchangePoints(platformProduct.getExchangePoints());
                spProduct.setStock(request.getQuantity());
                spProduct.setImageUrl(platformProduct.getImageUrl());
                spProduct.setDescription(platformProduct.getDescription());
                spProduct.setServiceProviderDeliveryFee(platformProduct.getServiceProviderDeliveryFee());
                spProduct.setStorageFee(platformProduct.getStorageFee());
                spProduct.setStatus("1");
                spProduct.setAuditStatus("approved");
                spProduct.setDelFlag("0");
                productExchangeMapper.insert(spProduct);
            } else {
                spProduct.setStock(spProduct.getStock() + request.getQuantity());
                spProduct.setUpdateBy(SecurityUtils.getUsername());
                spProduct.setUpdateTime(new Date());
                productExchangeMapper.updateById(spProduct);
            }

            // 服务商获得仓储费收入
            if (request.getTotalFee().compareTo(BigDecimal.ZERO) > 0) {
                sysUserMapper.increaseBalance(serviceProviderId, request.getTotalFee());
            }

            request.setStatus("completed");
            request.setCompleteTime(new Date());
            log.info("服务商补货审核通过，申请ID：{}，服务商获得仓储费：{}", requestId, request.getTotalFee());
        } else {
            request.setStatus("rejected");
            request.setRejectReason(rejectReason);
        }

        request.setAuditTime(new Date());
        request.setAuditBy(SecurityUtils.getUsername());
        request.setUpdateBy(SecurityUtils.getUsername());
        request.setUpdateTime(new Date());
        updateById(request);
    }

    /**
     * 根据商品名称查找指定merchantId的商品记录
     * <p>
     * 用于匹配商家/服务商/平台之间相同名称的商品，实现补货库存转移。
     * </p>
     *
     * @param merchantId 所属商家/服务商/平台（0=平台）的ID
     * @param productName 商品名称
     * @return 匹配的商品记录，不存在返回null
     */
    private ProductExchange findProductByNameForMerchant(Long merchantId, String productName) {
        LambdaQueryWrapper<ProductExchange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductExchange::getMerchantId, merchantId)
                .eq(ProductExchange::getName, productName)
                .eq(ProductExchange::getDelFlag, "0");
        return productExchangeMapper.selectOne(wrapper);
    }
}
