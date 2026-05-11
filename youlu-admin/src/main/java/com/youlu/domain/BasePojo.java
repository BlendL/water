package com.youlu.domain;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.Date;
@Data
public class BasePojo {
    //创建者id
    @TableField("create_by")
    private String createBy;
 
    //创建时间
    @TableField("create_time")
    private Date createTime;
 
    //更新者id
    @TableField("update_by")
    private String updateBy;
 
    //更新时间
    @TableField("update_time")
    private Date updateTime;
 
    //是否可用，2代表可用，0代表删除
    @TableField("del_flag")
    @TableLogic(value = "0", delval = "2")
    private String delFlag;
}