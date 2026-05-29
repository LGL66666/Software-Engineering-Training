package com.community.groupbuy.controller;

import com.community.groupbuy.common.BizException;
import com.community.groupbuy.domain.PaymentChannel;
import com.community.groupbuy.dto.WechatPayNotifyData;
import com.community.groupbuy.dto.WechatPayNotifyHeaders;
import com.community.groupbuy.service.OrderService;
import com.community.groupbuy.service.WechatPayNotifyParser;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay/wechat")
public class WechatPayController {
    private static final Logger log = LoggerFactory.getLogger(WechatPayController.class);
    private static final Pattern OUT_TRADE_ORDER_ID =
            Pattern.compile("^(?:GB|ORDER)[-_](\\d+)(?:[-_].*)?$");

    private final WechatPayNotifyParser notifyParser;
    private final OrderService orderService;

    public WechatPayController(WechatPayNotifyParser notifyParser, OrderService orderService) {
        this.notifyParser = notifyParser;
        this.orderService = orderService;
    }

    @PostMapping("/notify")
    public ResponseEntity<Map<String, String>> notify(
            @RequestBody String body,
            @RequestHeader("Wechatpay-Timestamp") String timestamp,
            @RequestHeader("Wechatpay-Nonce") String nonce,
            @RequestHeader("Wechatpay-Signature") String signature,
            @RequestHeader("Wechatpay-Serial") String serial
    ) {
        try {
            WechatPayNotifyData data = notifyParser.parse(
                    body,
                    new WechatPayNotifyHeaders(timestamp, nonce, signature, serial)
            );
            if (!"SUCCESS".equals(data.getTradeState())) {
                throw new BizException("WeChat payment is not successful");
            }
            Long orderId = resolveOrderId(data);
            orderService.applySuccessfulPayment(
                    orderId,
                    data.getAmount(),
                    PaymentChannel.WECHAT,
                    data.getOutTradeNo(),
                    data.getTransactionId()
            );
            return ResponseEntity.ok(Map.of("code", "SUCCESS", "message", "成功"));
        } catch (Exception ex) {
            log.warn("Failed to handle WeChat Pay notification: {}", ex.getMessage());
            return ResponseEntity.ok(Map.of("code", "FAIL", "message", ex.getMessage()));
        }
    }

    private Long resolveOrderId(WechatPayNotifyData data) {
        if (data.getAttach() != null && data.getAttach().matches("\\d+")) {
            return Long.valueOf(data.getAttach());
        }
        Matcher matcher = OUT_TRADE_ORDER_ID.matcher(data.getOutTradeNo() == null ? "" : data.getOutTradeNo());
        if (matcher.matches()) {
            return Long.valueOf(matcher.group(1));
        }
        throw new BizException("Cannot resolve order id from WeChat notification");
    }
}
