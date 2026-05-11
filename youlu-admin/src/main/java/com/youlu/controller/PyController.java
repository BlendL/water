package com.youlu.controller;
 

import com.youlu.common.annotation.Log;
import com.youlu.common.core.controller.BaseController;
import com.youlu.common.core.domain.AjaxResult;
import com.youlu.common.enums.BusinessType;
import com.youlu.generator.domain.GenTable;
import com.youlu.generator.mapper.GenTableMapper;
import com.youlu.util.MybatisPlusGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/py")
public class PyController extends BaseController {
 
    @Autowired
    private GenTableMapper genTableMapper;
 
    @Autowired
    private MybatisPlusGenerator mybatisPlusGenerator;
 
    /**
     * 生成Mybatis-plus代码
     * @param tableName
     * @return
     */
    @PreAuthorize("@ss.hasPermi('tool:gen:code')")
    @Log(title = "代码生成", businessType = BusinessType.GENCODE)
    @GetMapping("/tool/gen/genCode/{tableName}")
    public AjaxResult genCode(@PathVariable("tableName") String tableName) {
        GenTable table = genTableMapper.selectGenTableByName(tableName);
        String path = mybatisPlusGenerator.generatorToLocal(tableName, table);
        return success(path);
    }
}