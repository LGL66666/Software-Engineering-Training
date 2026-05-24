package com.community.groupbuy.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("commission_rule")
public class CommissionRule {
    @TableId
    private Long productId;
    private BigDecimal rate;

    public CommissionRule() {
    }

    public CommissionRule(Long productId, BigDecimal rate) {
        this.productId = productId;
        this.rate = rate;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }
}
