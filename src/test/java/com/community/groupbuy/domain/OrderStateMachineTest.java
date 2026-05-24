package com.community.groupbuy.domain;

import com.community.groupbuy.common.BizException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderStateMachineTest {

    @Test
    void fullPaymentMovesPendingOrderToPaid() {
        OrderStatus next = OrderStateMachine.nextAfterPayment(OrderStatus.PENDING_PAYMENT, PaymentType.FULL);

        assertEquals(OrderStatus.PAID, next);
    }

    @Test
    void depositPaymentRequiresTwoPaymentSteps() {
        OrderStatus depositPaid = OrderStateMachine.nextAfterPayment(
                OrderStatus.PENDING_PAYMENT,
                PaymentType.DEPOSIT_BALANCE
        );
        OrderStatus paid = OrderStateMachine.nextAfterPayment(depositPaid, PaymentType.DEPOSIT_BALANCE);

        assertEquals(OrderStatus.DEPOSIT_PAID, depositPaid);
        assertEquals(OrderStatus.PAID, paid);
    }

    @Test
    void verificationRequiresPaidOrder() {
        assertEquals(OrderStatus.VERIFIED, OrderStateMachine.nextAfterVerification(OrderStatus.PAID));
        assertThrows(BizException.class, () -> OrderStateMachine.nextAfterVerification(OrderStatus.PENDING_PAYMENT));
    }
}
