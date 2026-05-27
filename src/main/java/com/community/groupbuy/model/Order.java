package com.community.groupbuy.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.community.groupbuy.domain.OrderStatus;
import com.community.groupbuy.domain.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@TableName("group_order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long leaderId;
    private Long activityId;
    private Long productId;
    private int quantity;
    private PaymentType paymentType;
    private BigDecimal totalAmount;
    private BigDecimal depositAmount;
    private BigDecimal paidAmount;
    private OrderStatus status;
    private String verifyCode;
    private LocalDateTime createdAt;

    public Order() {
    }

    public Order(
            Long id,
            Long userId,
            Long leaderId,
            Long activityId,
            Long productId,
            int quantity,
            PaymentType paymentType,
            BigDecimal totalAmount,
            BigDecimal depositAmount
    ) {
        this.id = id;
        this.userId = userId;
        this.leaderId = leaderId;
        this.activityId = activityId;
        this.productId = productId;
        this.quantity = quantity;
        this.paymentType = paymentType;
        this.totalAmount = totalAmount;
        this.depositAmount = depositAmount;
        this.paidAmount = BigDecimal.ZERO;
        this.status = OrderStatus.PENDING_PAYMENT;
        this.verifyCode = UUID.randomUUID().toString().substring(0, 8);
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getVerifyCode() {
        return verifyCode;
    }

    public void setVerifyCode(String verifyCode) {
        this.verifyCode = verifyCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
