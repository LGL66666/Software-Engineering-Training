package com.community.groupbuy.service;

import com.community.groupbuy.dto.WechatPayNotifyData;
import com.community.groupbuy.dto.WechatPayNotifyHeaders;

public interface WechatPayNotifyParser {
    WechatPayNotifyData parse(String body, WechatPayNotifyHeaders headers);
}
