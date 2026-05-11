package com.youlu.system.service.impl;

import com.youlu.common.exception.ServiceException;
import com.youlu.system.domain.ProductMember;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Date;

class ProductServiceImplTest {

    private final ProductServiceImpl productService = new ProductServiceImpl();

    @Test
    void shouldRejectOnShelfWhenAuditNotApproved() throws Exception {
        Method method = ProductServiceImpl.class.getDeclaredMethod("validateCanOnShelf", String.class, String.class);
        method.setAccessible(true);
        Exception exception = Assertions.assertThrows(Exception.class,
                () -> method.invoke(productService, "1", "pending"));
        Assertions.assertTrue(exception.getCause() instanceof ServiceException);
        Assertions.assertTrue(exception.getCause().getMessage().contains("商品未审核通过"));
    }

    @Test
    void shouldAllowOffShelfWithoutApprovedAudit() throws Exception {
        Method method = ProductServiceImpl.class.getDeclaredMethod("validateCanOnShelf", String.class, String.class);
        method.setAccessible(true);
        Assertions.assertDoesNotThrow(() -> method.invoke(productService, "0", "pending"));
    }

    @Test
    void shouldApplyApproveAuditResult() throws Exception {
        ProductMember product = new ProductMember();
        Method method = ProductServiceImpl.class.getDeclaredMethod("applyAuditResult", ProductMember.class, String.class, Date.class, boolean.class, String.class);
        method.setAccessible(true);
        Date now = new Date();
        method.invoke(productService, product, "admin", now, true, null);
        Assertions.assertEquals("approved", product.getAuditStatus());
        Assertions.assertEquals("1", product.getStatus());
        Assertions.assertEquals("admin", product.getAuditBy());
        Assertions.assertEquals(now, product.getAuditTime());
        Assertions.assertNull(product.getRejectReason());
    }

    @Test
    void shouldApplyRejectAuditResult() throws Exception {
        ProductMember product = new ProductMember();
        Method method = ProductServiceImpl.class.getDeclaredMethod("applyAuditResult", ProductMember.class, String.class, Date.class, boolean.class, String.class);
        method.setAccessible(true);
        Date now = new Date();
        method.invoke(productService, product, "admin", now, false, "资料不完整");
        Assertions.assertEquals("rejected", product.getAuditStatus());
        Assertions.assertEquals("0", product.getStatus());
        Assertions.assertEquals("资料不完整", product.getRejectReason());
    }
}
