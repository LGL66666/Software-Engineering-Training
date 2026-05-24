package com.community.groupbuy.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WechatPayProperties {
    private final boolean enabled;
    private final String merchantId;
    private final String certificatePath;
    private final String notifyUrl;

    public WechatPayProperties(
            @Value("${group-buy.wechat-pay.enabled:false}") boolean enabled,
            @Value("${group-buy.wechat-pay.merchant-id:}") String merchantId,
            @Value("${group-buy.wechat-pay.certificate-path:}") String certificatePath,
            @Value("${group-buy.wechat-pay.notify-url:}") String notifyUrl
    ) {
        this.enabled = enabled;
        this.merchantId = merchantId;
        this.certificatePath = certificatePath;
        this.notifyUrl = notifyUrl;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getCertificatePath() {
        return certificatePath;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }
}
