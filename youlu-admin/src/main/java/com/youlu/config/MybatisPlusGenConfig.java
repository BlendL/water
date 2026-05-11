package com.youlu.config;
 
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
 
@Data
@Component
@ConfigurationProperties(prefix = "generator")
public class MybatisPlusGenConfig {
 
    // 作者
    private String author;
 
    // 模板路径
    private String generatorPath;
 
    // 文件存在是否覆盖
    private boolean fileOverride;
 
    // java代码保存路径
    private String javaPath;
 
    // 默认生成包路径
    private String packageName;
 
    // 自动去除表前缀
    private boolean autoRemovePre;
 
    // 表前缀
    private String tablePrefix;
 
    // 前端代码保存路径
    private String uiPath;
 
    // js代码保存路径
    private String jsPath;
 
    // 页面代码路径
    private String viewPath;
}