package com.youlu.system.task;

import com.youlu.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 角色晋升定时任务
 *
 * @author water
 */
@Component("promotionTask")
public class PromotionTask {

    private static final Logger log = LoggerFactory.getLogger(PromotionTask.class);

    @Autowired
    private ISysUserService sysUserService;

    /**
     * 执行角色晋升检查
     * 推广员 -> 经理：直推30个推广员
     * 经理 -> 总监：直推10个经理
     */
    public void checkPromotion() {
        log.info("开始执行角色晋升检查任务");
        try {
            sysUserService.checkAndPromote();
            log.info("角色晋升检查任务执行完成");
        } catch (Exception e) {
            log.error("角色晋升检查任务执行失败", e);
        }
    }
}
