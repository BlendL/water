package com.youlu.manager.controller;

import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.enums.BusinessType;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.ProductPermissionUtils;
import com.youlu.manager.dto.ProductAuditApproveRequest;
import com.youlu.manager.dto.ProductAuditListRequest;
import com.youlu.manager.dto.ProductAuditRejectRequest;
import com.youlu.manager.dto.ProductSaveRequest;
import com.youlu.manager.dto.ProductStatusRequest;
import com.youlu.manager.dto.ProductStockRequest;
import com.youlu.system.domain.vo.AuditProductQuery;
import com.youlu.system.domain.vo.AuditProductView;
import com.youlu.system.domain.vo.ProductSaveParam;
import com.youlu.system.domain.vo.ProductView;
import com.youlu.system.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端商品接口
 *
 * @author water
 */
@RestController
@RequestMapping("/manager/products")
public class ManagerProductController extends BaseController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ProductPermissionUtils productPermissionUtils;

    /**
     * 商品列表
     */
    @GetMapping("/{mallType}/list")
    public TableDataInfo list(@PathVariable String mallType,
                              @RequestParam(required = false) String name,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false) String auditStatus) {
        startPage();
        List<ProductView> list = productService.selectManageProductList(mallType, name, status, auditStatus);
        return getDataTable(list);
    }

    /**
     * 新增商品
     */
    @Log(title = "新增商品", businessType = BusinessType.INSERT)
    @PostMapping("/{mallType}")
    public AjaxResult add(@PathVariable String mallType, @RequestBody ProductSaveRequest request) {
//        if (!productPermissionUtils.canUpload(mallType)) {
//            return AjaxResult.error("无权限上传商品");
//        }
        ProductSaveParam param = new ProductSaveParam();
        org.springframework.beans.BeanUtils.copyProperties(request, param);
        return AjaxResult.success(productService.addProduct(mallType, param));
    }

    /**
     * 编辑商品
     */
    @Log(title = "编辑商品", businessType = BusinessType.UPDATE)
    @PutMapping("/{mallType}/{id}")
    public AjaxResult edit(@PathVariable String mallType, @PathVariable Long id,
                           @RequestBody ProductSaveRequest request) {
        ProductSaveParam param = new ProductSaveParam();
        org.springframework.beans.BeanUtils.copyProperties(request, param);
        productService.updateProduct(mallType, id, param);
        return AjaxResult.success();
    }

    /**
     * 删除商品
     */
    @PreAuthorize("@ss.hasPermi('system:product:remove')")
    @Log(title = "删除商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{mallType}/{id}")
    public AjaxResult remove(@PathVariable String mallType, @PathVariable Long id) {
        productService.deleteProduct(mallType, id);
        return AjaxResult.success();
    }

    /**
     * 调整库存
     */
    @PreAuthorize("@ss.hasPermi('system:product:stock')")
    @Log(title = "调整商品库存", businessType = BusinessType.UPDATE)
    @PutMapping("/{mallType}/{id}/stock")
    public AjaxResult updateStock(@PathVariable String mallType, @PathVariable Long id,
                                  @RequestBody ProductStockRequest request) {
        productService.updateProductStock(mallType, id, request.getStock());
        return AjaxResult.success();
    }

    /**
     * 商品上下架
     */
    @PreAuthorize("@ss.hasPermi('system:product:status')")
    @Log(title = "商品上下架", businessType = BusinessType.UPDATE)
    @PutMapping("/{mallType}/{id}/status")
    public AjaxResult updateStatus(@PathVariable String mallType, @PathVariable Long id,
                                   @RequestBody ProductStatusRequest request) {
        productService.updateProductStatus(mallType, id, request.getStatus());
        return AjaxResult.success();
    }

    /**
     * 待审核商品列表
     */
    @PreAuthorize("@ss.hasPermi('system:product:audit')")
    @GetMapping("/audit/list")
    public TableDataInfo auditList(ProductAuditListRequest request) {
        startPage();
        AuditProductQuery query = new AuditProductQuery();
        org.springframework.beans.BeanUtils.copyProperties(request, query);
        List<AuditProductView> list = productService.selectAuditProductList(query);
        return getDataTable(list);
    }

    /**
     * 审核通过
     */
    @PreAuthorize("@ss.hasPermi('system:product:audit')")
    @Log(title = "商品审核通过", businessType = BusinessType.UPDATE)
    @PostMapping("/audit/approve")
    public AjaxResult approve(@RequestBody ProductAuditApproveRequest request) {
        productService.approveProduct(request.getMallType(), request.getId(), getUsername());
        return AjaxResult.success();
    }

    /**
     * 审核拒绝
     */
    @PreAuthorize("@ss.hasPermi('system:product:audit')")
    @Log(title = "商品审核拒绝", businessType = BusinessType.UPDATE)
    @PostMapping("/audit/reject")
    public AjaxResult reject(@RequestBody ProductAuditRejectRequest request) {
        productService.rejectProduct(request.getMallType(), request.getId(), request.getRejectReason(), getUsername());
        return AjaxResult.success();
    }
}
