package com.community.groupbuy.dto;

public class WechatPayNotifyHeaders {
    private final String timestamp;
    private final String nonce;
    private final String signature;
    private final String serial;

    public WechatPayNotifyHeaders(String timestamp, String nonce, String signature, String serial) {
        this.timestamp = timestamp;
        this.nonce = nonce;
        this.signature = signature;
        this.serial = serial;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getNonce() {
        return nonce;
    }

    public String getSignature() {
        return signature;
    }

    public String getSerial() {
        return serial;
    }
}
