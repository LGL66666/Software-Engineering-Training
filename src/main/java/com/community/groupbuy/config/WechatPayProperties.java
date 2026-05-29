package com.community.groupbuy.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WechatPayProperties {
    private final boolean enabled;
    private final String appId;
    private final String merchantId;
    private final String merchantSerialNo;
    private final String apiV3Key;
    private final String privateKeyPath;
    private final String notifyUrl;

    public WechatPayProperties(
            @Value("${group-buy.wechat-pay.enabled:false}") boolean enabled,
            @Value("${group-buy.wechat-pay.appid:}") String appId,
            @Value("${group-buy.wechat-pay.merchant-id:}") String merchantId,
            @Value("${group-buy.wechat-pay.merchant-serial-no:}") String merchantSerialNo,
            @Value("${group-buy.wechat-pay.api-v3-key:}") String apiV3Key,
            @Value("${group-buy.wechat-pay.private-key-path:}") String privateKeyPath,
            @Value("${group-buy.wechat-pay.notify-url:}") String notifyUrl
    ) {
        this.enabled = enabled;
        this.appId = appId;
        this.merchantId = merchantId;
        this.merchantSerialNo = merchantSerialNo;
        this.apiV3Key = apiV3Key;
        this.privateKeyPath = privateKeyPath;
        this.notifyUrl = notifyUrl;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getAppId() {
        return appId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getMerchantSerialNo() {
        return merchantSerialNo;
    }

    public String getApiV3Key() {
        return apiV3Key;
    }

    public String getPrivateKeyPath() {
        return privateKeyPath;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }
}
