package com.youlu.client.controller;

import com.youlu.client.dto.ClientProductSaveRequest;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.core.page.TableDataInfo;
import com.youlu.common.exception.ServiceException;
import com.youlu.common.utils.ProductPermissionUtils;
import com.youlu.system.domain.vo.ProductSaveParam;
import com.youlu.system.domain.vo.ProductView;
import com.youlu.system.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端商品接口
 *
 * @author water
 */
@RestController
@RequestMapping("/client/products")
public class ClientProductController extends BaseController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ProductPermissionUtils productPermissionUtils;

    /**
     * 商品列表
     */
    @GetMapping("/{mallType}")
    public TableDataInfo list(@PathVariable String mallType,
                              @RequestParam(required = false) String keyword) {
        if (!productPermissionUtils.canViewMall(mallType)) {
            throw new ServiceException("无权限访问该商城", 403);
        }
        startPage();
        List<ProductView> list = productService.selectClientProductList(mallType, keyword);
        return getDataTable(list);
    }

    /**
     * 商品详情
     */
    @GetMapping("/{mallType}/{id}")
    public AjaxResult detail(@PathVariable String mallType, @PathVariable Long id) {
        if (!productPermissionUtils.canViewMall(mallType)) {
            throw new ServiceException("无权限访问该商城", 403);
        }
        ProductView product = productService.selectClientProductDetail(mallType, id);
        if (product == null) {
            return AjaxResult.error("商品不存在或不可访问");
        }
        return AjaxResult.success(product);
    }

    /**
     * 客户端上传商品
     */
    @PostMapping("/{mallType}")
    public AjaxResult add(@PathVariable String mallType, @RequestBody ClientProductSaveRequest request) {
        if (!productPermissionUtils.canUpload(mallType)) {
            return AjaxResult.error("无权限上传商品");
        }
        ProductSaveParam param = new ProductSaveParam();
        org.springframework.beans.BeanUtils.copyProperties(request, param);
        return AjaxResult.success(productService.addProduct(mallType, param));
    }
}
