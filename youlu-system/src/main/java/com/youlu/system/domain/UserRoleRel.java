package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户角色关系实体 user_role_rel
 * <p>
 * 用于记录业务员角色（推广员/经理/总监）及其审核状态，
 * 与系统角色表 sys_user_role 独立，面向业务分销体系。
 * </p>
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_role_rel")
public class UserRoleRel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 角色代码: promoter, manager, director */
    private String roleCode;

    /** 审核状态: pending, approved, rejected */
    private String auditStatus;

    /** 删除标志 */
    private String delFlag;
}
