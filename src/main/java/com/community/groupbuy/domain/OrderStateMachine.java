package com.community.groupbuy.domain;

import com.community.groupbuy.common.BizException;

public final class OrderStateMachine {
    private OrderStateMachine() {
    }

    public static OrderStatus nextAfterPayment(OrderStatus current, PaymentType paymentType) {
        if (current == OrderStatus.PENDING_PAYMENT && paymentType == PaymentType.FULL) {
            return OrderStatus.PAID;
        }
        if (current == OrderStatus.PENDING_PAYMENT && paymentType == PaymentType.DEPOSIT_BALANCE) {
            return OrderStatus.DEPOSIT_PAID;
        }
        if (current == OrderStatus.DEPOSIT_PAID) {
            return OrderStatus.PAID;
        }
        throw new BizException("Current order status does not allow payment");
    }

    public static OrderStatus nextAfterVerification(OrderStatus current) {
        if (current == OrderStatus.PAID) {
            return OrderStatus.VERIFIED;
        }
        throw new BizException("Only paid orders can be verified");
    }

    public static OrderStatus nextAfterCommissionSettlement(OrderStatus current) {
        if (current == OrderStatus.VERIFIED) {
            return OrderStatus.COMPLETED;
        }
        throw new BizException("Only verified orders can be completed");
    }
}
