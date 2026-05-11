package com.youlu.system.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * 待审核商品统一视图对象
 *
 * @author water
 */
@Data
public class AuditProductView {

    private String mallType;

    private Long id;

    private String name;

    private String auditStatus;

    private String createBy;

    private Date createTime;
}
