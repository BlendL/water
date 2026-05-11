package com.youlu.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.youlu.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 星火值流水实体 star_point_record
 *
 * @author water
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("star_point_record")
public class StarPointRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 变动数量（正增加，负减少） */
    private Long amount;

    /** 类型: vip_gift, order, invite, purchase, activity, exchange, lottery */
    private String type;

    /** 关联业务ID */
    private String relatedId;

    /** 备注 */
    private String remark;
}
