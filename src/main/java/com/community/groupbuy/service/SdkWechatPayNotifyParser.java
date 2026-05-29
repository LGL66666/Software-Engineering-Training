package com.community.groupbuy.service;

import com.community.groupbuy.common.BizException;
import com.community.groupbuy.dto.WechatPayNotifyData;
import com.community.groupbuy.dto.WechatPayNotifyHeaders;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "group-buy.wechat-pay", name = "enabled", havingValue = "true")
public class SdkWechatPayNotifyParser implements WechatPayNotifyParser {
    private final WxPayService wxPayService;

    public SdkWechatPayNotifyParser(WxPayService wxPayService) {
        this.wxPayService = wxPayService;
    }

    @Override
    public WechatPayNotifyData parse(String body, WechatPayNotifyHeaders headers) {
        SignatureHeader signatureHeader = new SignatureHeader();
        signatureHeader.setTimeStamp(headers.getTimestamp());
        signatureHeader.setNonce(headers.getNonce());
        signatureHeader.setSignature(headers.getSignature());
        signatureHeader.setSerial(headers.getSerial());

        try {
            WxPayNotifyV3Result notifyResult = wxPayService.parseOrderNotifyV3Result(body, signatureHeader);
            WxPayNotifyV3Result.DecryptNotifyResult result = notifyResult.getResult();
            BigDecimal amount = BigDecimal.valueOf(result.getAmount().getTotal())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            return new WechatPayNotifyData(
                    result.getOutTradeNo(),
                    result.getTransactionId(),
                    result.getTradeState(),
                    amount,
                    result.getAttach()
            );
        } catch (WxPayException ex) {
            throw new BizException("Invalid WeChat Pay notification");
        }
    }
}
