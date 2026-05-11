package com.youlu.system.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.SecurityUtils;
import com.youlu.system.domain.ExchangeRecords;
import com.youlu.system.domain.LotteryLogs;
import com.youlu.system.domain.ProductExchange;
import com.youlu.system.mapper.ExchangeRecordsMapper;
import com.youlu.system.mapper.LotteryLogsMapper;
import com.youlu.system.mapper.ProductExchangeMapper;
import com.youlu.system.service.IExchangeService;
import com.youlu.system.service.IStarPointService;
import com.youlu.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 星火商城兑换服务实现
 *
 * @author water
 */
@Service
public class ExchangeServiceImpl extends ServiceImpl<ExchangeRecordsMapper, ExchangeRecords> implements IExchangeService {

    /** 商家核销返佣比例（10%） */
    private static final double MERCHANT_REWARD_RATE = 0.10;

    @Autowired
    private ProductExchangeMapper productExchangeMapper;

    @Autowired
    private ExchangeRecordsMapper exchangeRecordsMapper;

    @Autowired
    private LotteryLogsMapper lotteryLogsMapper;

    @Autowired
    private IStarPointService starPointService;

    @Autowired
    private ISysUserService sysUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeRecords exchangeProduct(Long userId, Long productId) {
        // 查询商品信息
        ProductExchange product = productExchangeMapper.selectById(productId);
        if (product == null) {
            throw new ServiceException("商品不存在");
        }
        if (!"1".equals(product.getStatus())) {
            throw new ServiceException("商品已下架");
        }
        if (!"approved".equals(product.getAuditStatus())) {
            throw new ServiceException("商品未通过审核");
        }
        if (product.getStock() == null || product.getStock() <= 0) {
            throw new ServiceException("商品库存不足");
        }
        // CAS扣减商品库存
        int rows = productExchangeMapper.decreaseStock(productId, product.getStock());
        if (rows == 0) {
            throw new ServiceException("库存不足，请重试");
        }
        // 扣减用户星火值
        Long exchangePoints = product.getExchangePoints();
        if (exchangePoints == null || exchangePoints <= 0) {
            throw new ServiceException("商品兑换值异常");
        }
        starPointService.decreaseStarPoints(userId, exchangePoints, "exchange",
                String.valueOf(productId), "兑换商品:" + product.getName());
        // 生成核销码
        String code = generateVerifyCode();
        // 保存兑换记录
        ExchangeRecords record = new ExchangeRecords();
        record.setUserId(userId);
        record.setProductId(productId);
        record.setProductName(product.getName());
        record.setExchangePoints(exchangePoints);
        record.setExchangeCode(code);
        record.setMerchantId(product.getMerchantId());
        record.setStatus("0");
        record.setCreateBy(getOperator());
        record.setCreateTime(new Date());
        record.setUpdateBy(getOperator());
        record.setUpdateTime(new Date());
        record.setDelFlag("0");
        exchangeRecordsMapper.insert(record);
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyCode(Long merchantId, String code, String type) {
        if ("exchange".equals(type)) {
            verifyExchangeCode(merchantId, code);
        } else if ("lottery".equals(type)) {
            verifyLotteryCode(merchantId, code);
        } else {
            throw new ServiceException("不支持的核销类型");
        }
    }

    @Override
    public List<ExchangeRecords> listUserUnverifiedCodes(Long userId) {
        LambdaQueryWrapper<ExchangeRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExchangeRecords::getUserId, userId)
               .eq(ExchangeRecords::getStatus, "0")
               .eq(ExchangeRecords::getDelFlag, "0")
               .orderByDesc(ExchangeRecords::getCreateTime);
        return exchangeRecordsMapper.selectList(wrapper);
    }

    private void verifyExchangeCode(Long merchantId, String code) {
        ExchangeRecords record = exchangeRecordsMapper.selectOne(
                new LambdaQueryWrapper<ExchangeRecords>()
                        .eq(ExchangeRecords::getExchangeCode, code)
                        .eq(ExchangeRecords::getStatus, "0")
                        .eq(ExchangeRecords::getDelFlag, "0")
                        .last("limit 1"));
        if (record == null) {
            throw new ServiceException("核销码无效或已核销");
        }
        if (!record.getMerchantId().equals(merchantId)) {
            throw new ServiceException("无权限核销此码");
        }
        Date now = new Date();
        record.setStatus("1");
        record.setVerifyTime(now);
        record.setUpdateBy(getOperator());
        record.setUpdateTime(now);
        exchangeRecordsMapper.updateById(record);
        // 商家获得兑换星火值的10%作为星火值余额
        Long rewardPoints = Math.max(1, (long) (record.getExchangePoints() * MERCHANT_REWARD_RATE));
        sysUserService.addStarPoints(merchantId, rewardPoints, "exchange_reward",
                String.valueOf(record.getId()), "核销兑换码返佣");
    }

    private void verifyLotteryCode(Long merchantId, String code) {
        LotteryLogs log = lotteryLogsMapper.selectOne(
                new LambdaQueryWrapper<LotteryLogs>()
                        .eq(LotteryLogs::getExchangeCode, code)
                        .eq(LotteryLogs::getStatus, "0")
                        .eq(LotteryLogs::getDelFlag, "0")
                        .last("limit 1"));
        if (log == null) {
            throw new ServiceException("核销码无效或已核销");
        }
        Date now = new Date();
        log.setStatus("1");
        log.setUpdateBy(getOperator());
        log.setUpdateTime(now);
        lotteryLogsMapper.updateById(log);
    }

    private String generateVerifyCode() {
        return IdUtil.fastSimpleUUID().toUpperCase().substring(0, 16);
    }

    private String getOperator() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception e) {
            return "system";
        }
    }
}
