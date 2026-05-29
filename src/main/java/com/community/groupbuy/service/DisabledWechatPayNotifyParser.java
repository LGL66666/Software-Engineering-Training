package com.community.groupbuy.service;

import com.community.groupbuy.common.BizException;
import com.community.groupbuy.dto.WechatPayNotifyData;
import com.community.groupbuy.dto.WechatPayNotifyHeaders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "group-buy.wechat-pay", name = "enabled", havingValue = "false", matchIfMissing = true)
public class DisabledWechatPayNotifyParser implements WechatPayNotifyParser {
    @Override
    public WechatPayNotifyData parse(String body, WechatPayNotifyHeaders headers) {
        throw new BizException("WeChat Pay is not enabled");
    }
}
