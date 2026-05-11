package com.youlu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlu.system.domain.ProductExchange;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 星火商城商品Mapper
 *
 * @author water
 */
public interface ProductExchangeMapper extends BaseMapper<ProductExchange> {

    /**
     * CAS方式扣减星火商城商品库存（防止超卖）
     *
     * @param id       商品ID
     * @param oldStock 当前库存值（乐观锁）
     * @return 影响行数
     */
    @Update("update products_exchange set stock = stock - 1, update_time = sysdate() where id = #{id} and stock = #{oldStock} and stock > 0")
    int decreaseStock(@Param("id") Long id, @Param("oldStock") Integer oldStock);
}
