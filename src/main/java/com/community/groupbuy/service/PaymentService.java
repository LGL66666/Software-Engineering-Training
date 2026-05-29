package com.community.groupbuy.service;

import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.PaymentChannel;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.PaymentRecord;
import java.math.BigDecimal;

public interface PaymentService {
    PaymentRecord payWithMockChannel(Order order, BigDecimal amount);

    PaymentRecord recordSuccessfulPayment(
            Order order,
            BigDecimal amount,
            PaymentChannel channel,
            String outTradeNo,
            String transactionId
    );

    PaymentRecord findByOutTradeNo(String outTradeNo);

    PageResult<PaymentRecord> listAll(int page, int size);

    PageResult<PaymentRecord> listByOrder(Long orderId, int page, int size);
}
