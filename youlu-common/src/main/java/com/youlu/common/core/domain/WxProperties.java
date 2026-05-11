package com.youlu.common.core.domain;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wx")
@Data
public class WxProperties {

    private String appId;
    private String appSecret;
    private String bindUrl;
    private String callback;
}
