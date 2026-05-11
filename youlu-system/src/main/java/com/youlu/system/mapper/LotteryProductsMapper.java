package com.youlu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlu.system.domain.LotteryProducts;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 奖品表Mapper
 *
 * @author water
 */
public interface LotteryProductsMapper extends BaseMapper<LotteryProducts> {

    /**
     * CAS方式扣减奖品库存（防止超卖）
     *
     * @param id      奖品ID
     * @param oldStock 当前库存值（乐观锁）
     * @return 影响行数
     */
    @Update("update lottery_products set stock = stock - 1, update_time = sysdate() where id = #{id} and stock = #{oldStock} and stock > 0")
    int decreaseStock(@Param("id") Long id, @Param("oldStock") Integer oldStock);
}
