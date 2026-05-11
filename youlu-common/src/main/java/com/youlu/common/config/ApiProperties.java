package com.youlu.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * API地址配置
 *
 * @author Chopper
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "youlu.api")
public class ApiProperties {


    /**
     * 买家api
     */
    private String buyer;

}
