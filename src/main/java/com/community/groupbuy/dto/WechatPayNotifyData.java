package com.community.groupbuy.dto;

import java.math.BigDecimal;

public class WechatPayNotifyData {
    private final String outTradeNo;
    private final String transactionId;
    private final String tradeState;
    private final BigDecimal amount;
    private final String attach;

    public WechatPayNotifyData(
            String outTradeNo,
            String transactionId,
            String tradeState,
            BigDecimal amount,
            String attach
    ) {
        this.outTradeNo = outTradeNo;
        this.transactionId = transactionId;
        this.tradeState = tradeState;
        this.amount = amount;
        this.attach = attach;
    }

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getTradeState() {
        return tradeState;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getAttach() {
        return attach;
    }
}
