package com.community.groupbuy.config;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "group-buy.wechat-pay", name = "enabled", havingValue = "true")
public class WechatPaySdkConfig {
    @Bean
    public WxPayService wxPayService(WechatPayProperties properties) {
        WxPayConfig config = new WxPayConfig();
        config.setAppId(properties.getAppId());
        config.setMchId(properties.getMerchantId());
        config.setCertSerialNo(properties.getMerchantSerialNo());
        config.setApiV3Key(properties.getApiV3Key());
        config.setPrivateKeyPath(properties.getPrivateKeyPath());
        config.setNotifyUrl(properties.getNotifyUrl());

        WxPayService service = new WxPayServiceImpl();
        service.setConfig(config);
        return service;
    }
}
