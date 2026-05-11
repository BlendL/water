package com.youlu.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.youlu.common.constant.Constants;
import com.youlu.config.MybatisPlusGenConfig;
import com.youlu.domain.BasePojo;
import com.youlu.generator.domain.GenTable;
import com.youlu.generator.service.GenTableServiceImpl;
import com.youlu.generator.util.VelocityInitializer;
import com.youlu.generator.util.VelocityUtils;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.StringWriter;
import java.util.HashMap;
 
@Component("mybatisPlusGenerator" )
public class MybatisPlusGenerator {
 
    @Value("${spring.datasource.druid.master.url}" )
    private String mysqlUrl;
 
    @Value("${spring.datasource.druid.master.username}" )
    private String mysqlUsername;
 
    @Value("${spring.datasource.druid.master.password}" )
    private String mysqlPassword;
 
    @Autowired
    private MybatisPlusGenConfig mybatisPlusGenConfig;
 
    /**
     * 生成到本地
     *
     * @param tableName 表名
     * @param table     生成表单
     */
    public String generatorToLocal(String tableName, GenTable table) {
 
        //  业务名
        String businessName = table.getBusinessName();
        // 模板保存路径
        String templatePath = mybatisPlusGenConfig.getGeneratorPath();
        String plusTemplatePath = templatePath + "/plus/";
        String packageName = mybatisPlusGenConfig.getPackageName();
        if (StrUtil.isBlank(packageName)) {
            packageName = table.getPackageName();
        } else {
            packageName = packageName + "." + businessName;
        }
        String outputDir = System.getProperty("user.dir" ) + "/" + mybatisPlusGenConfig.getJavaPath();
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setOutputDir(outputDir) // 设置输出目录
                .setAuthor(mybatisPlusGenConfig.getAuthor()) // 设置作者
                .setServiceName("%sService" ) // 设置Service接口名后缀
                .setIdType(IdType.ASSIGN_UUID) // 设置主键生成策略
                .setDateType(DateType.ONLY_DATE) // 设置时间类型为Date
                .setFileOverride(mybatisPlusGenConfig.isFileOverride()) // 是否覆盖已有文件
                .setOpen(false);                //生成成功后不自动打开文件夹
 
        // 数据源配置
        DataSourceConfig dataSourceConfig = new DataSourceConfig();
        dataSourceConfig.setDbType(DbType.MYSQL) // 设置数据库类型
                .setUrl(mysqlUrl) // 数据库连接URL
                .setUsername(mysqlUsername) // 数据库用户名
                .setPassword(mysqlPassword) // 数据库密码
                .setDriverName("com.mysql.cj.jdbc.Driver" ); // 数据库驱动类名
 
        // 策略配置
        StrategyConfig strategyConfig = new StrategyConfig();
        strategyConfig.setInclude(tableName) // 指定需要生成代码的表名
                .setNaming(NamingStrategy.underline_to_camel) // 设置表名转类名策略
                .setColumnNaming(NamingStrategy.underline_to_camel) // 设置列名转属性名策略
                .setEntityLombokModel(true) // 设置实体类使用Lombok模型
                .setRestControllerStyle(true) // 设置Controller使用REST风格
                .setSuperEntityClass(BasePojo.class)    // 设置继承父类
                .setSuperEntityColumns("create_by", "create_time", "update_by", "update_time", "del_flag" ) // 设置公共字段
                .setEntityTableFieldAnnotationEnable(true); //生成@TableField注解
 
        if (mybatisPlusGenConfig.isAutoRemovePre()) {
            strategyConfig.setTablePrefix(new String[]{mybatisPlusGenConfig.getTablePrefix()}); // 设置过滤表名前缀
        }
 
        // 包配置
        PackageConfig packageConfig = new PackageConfig();
        packageConfig.setParent(packageName) // 设置父包名
                .setMapper("mapper" ) // 设置Mapper接口所在的子包名
                .setEntity("domain" ) // 设置实体类所在的子包名
                .setController("controller" ) // 设置Controller所在的子包名
                .setService("service" ); // 设置Service所在的子包名
//                .setXml("mapper"); // 设置Mapper XML文件所在的子包名
 
        // 模板配置
        TemplateConfig templateConfig = new TemplateConfig();
        templateConfig.setXml(null) // 不生成XML文件
                .setController(plusTemplatePath + "controller.java.vm" ) // 设置Controller类模板路径
                .setEntity(plusTemplatePath + "entity.java.vm" ) // 设置实体类模板路径
                .setMapper(plusTemplatePath + "mapper.java.vm" ) // 设置Mapper接口模板路径
                .setService(plusTemplatePath + "service.java.vm" ) // 设置Service接口模板路径
                .setServiceImpl(plusTemplatePath + "serviceImpl.java.vm" ); // 设置ServiceImpl类模板路径
 
        //注入配置
        InjectionConfig cfg = new InjectionConfig() {
            @Override
            public void initMap() {
                // 自定义 Map 对象，可以在模板中通过 cfg.xxx 引用
                this.setMap(new HashMap<String, Object>() {{
                    put("moduleName", table.getModuleName());   // 模块名（英文）
                    put("businessName", businessName); // 业务名（英文）
                    put("functionName", table.getFunctionName()); // 功能名（中文）
                    put("javaType", "String" ); // 表主键java类型
                }});
            }
 
        };
 
        // 整合配置
        AutoGenerator autoGenerator = new AutoGenerator();
        autoGenerator.setGlobalConfig(globalConfig)
                .setDataSource(dataSourceConfig)
                .setStrategy(strategyConfig)
                .setPackageInfo(packageConfig)
                .setTemplate(templateConfig)
                .setCfg(cfg);
 
        // 执行生成
        autoGenerator.execute();
        generatorUI(businessName, table);
        String packageSrc = StrUtil.replace(packageName, ".", "/" );
        String savePath = StrUtil.replace(outputDir + "/" + packageSrc, "\\", "/");
        return savePath;
    }
 
    /**
     * 生成前端vue和js文件
     *
     * @param name  业务名
     * @param table 表信息
     */
    public void generatorUI(String name, GenTable table) {
        String templatePath = mybatisPlusGenConfig.getGeneratorPath();
        boolean fileOverride = mybatisPlusGenConfig.isFileOverride();
        // 设置主键列信息
        new GenTableServiceImpl().setPkColumn(table);
        VelocityInitializer.initVelocity();
        VelocityContext context = VelocityUtils.prepareContext(table);
        String uiPath = System.getProperty("user.dir" ) + "/" + mybatisPlusGenConfig.getUiPath();
 
        // 保存js文件
        String jsTemplate = templatePath + "/js/api.js.vm";
        String jsPath = uiPath + "/" + mybatisPlusGenConfig.getJsPath() + "/" + name;
        String jsFileName = name + ".js";
        saveUIFile(jsPath, jsFileName, context, jsTemplate, fileOverride);
 
        // 保存view文件
        String viewTemplate = templatePath + "/vue/index.vue.vm";
        String viewPath = uiPath + "/" + mybatisPlusGenConfig.getViewPath() + "/" + name;
        String viewFileName = "index.vue";
        saveUIFile(viewPath, viewFileName, context, viewTemplate, fileOverride);
 
    }
 
    /**
     * 保存前端文件
     * @param directoryPath 路径
     * @param fileName  文件名
     * @param context   内容
     * @param template  模板
     * @param fileOverride  是否覆盖
     */
    public void saveUIFile(String directoryPath, String fileName, VelocityContext context, String template, boolean fileOverride) {
        StringWriter sw = new StringWriter();
        Template tpl = Velocity.getTemplate(template, Constants.UTF8);
        tpl.merge(context, sw);
        FileUtil.mkdir(directoryPath);
        File file = new File(directoryPath + "/" + fileName);
        if (fileOverride || !file.exists()) {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(file);
                fos.write(sw.toString().getBytes());
                fos.flush();
                fos.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}