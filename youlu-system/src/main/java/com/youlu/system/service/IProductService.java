package com.youlu.system.service;

import com.youlu.system.domain.vo.AuditProductQuery;
import com.youlu.system.domain.vo.AuditProductView;
import com.youlu.system.domain.vo.ProductSaveParam;
import com.youlu.system.domain.vo.ProductView;

import java.util.List;

/**
 * 商品服务接口
 *
 * @author water
 */
public interface IProductService {

    /**
     * 查询客户端商品列表
     *
     * @param mallType 商城类型
     * @param keyword 关键字
     * @return 商品列表
     */
    List<ProductView> selectClientProductList(String mallType, String keyword);

    /**
     * 查询客户端商品详情
     *
     * @param mallType 商城类型
     * @param id 商品ID
     * @return 商品详情
     */
    ProductView selectClientProductDetail(String mallType, Long id);

    /**
     * 查询管理端商品列表
     *
     * @param mallType 商城类型
     * @param name 商品名称
     * @param status 上下架状态
     * @param auditStatus 审核状态
     * @return 商品列表
     */
    List<ProductView> selectManageProductList(String mallType, String name, String status, String auditStatus);

    /**
     * 新增商品
     *
     * @param mallType 商城类型
     * @param request 保存请求
     * @return 商品ID
     */
    Long addProduct(String mallType, ProductSaveParam request);

    /**
     * 编辑商品
     *
     * @param mallType 商城类型
     * @param id 商品ID
     * @param request 保存请求
     */
    void updateProduct(String mallType, Long id, ProductSaveParam request);

    /**
     * 删除商品
     *
     * @param mallType 商城类型
     * @param id 商品ID
     */
    void deleteProduct(String mallType, Long id);

    /**
     * 调整库存
     *
     * @param mallType 商城类型
     * @param id 商品ID
     * @param stock 库存
     */
    void updateProductStock(String mallType, Long id, Integer stock);

    /**
     * 更新上下架状态
     *
     * @param mallType 商城类型
     * @param id 商品ID
     * @param status 状态
     */
    void updateProductStatus(String mallType, Long id, String status);

    /**
     * 查询待审核商品列表
     *
     * @param query 查询条件
     * @return 待审核商品列表
     */
    List<AuditProductView> selectAuditProductList(AuditProductQuery query);

    /**
     * 审核通过商品
     *
     * @param mallType 商城类型
     * @param id 商品ID
     * @param auditBy 审核人
     */
    void approveProduct(String mallType, Long id, String auditBy);

    /**
     * 审核拒绝商品
     *
     * @param mallType 商城类型
     * @param id 商品ID
     * @param rejectReason 拒绝原因
     * @param auditBy 审核人
     */
    void rejectProduct(String mallType, Long id, String rejectReason, String auditBy);
}
