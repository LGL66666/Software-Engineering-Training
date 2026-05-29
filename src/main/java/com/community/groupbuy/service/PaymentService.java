package com.community.groupbuy.service;

import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.PaymentRecord;
import java.math.BigDecimal;

public interface PaymentService {
    PaymentRecord payWithMockChannel(Order order, BigDecimal amount);

    PageResult<PaymentRecord> listAll(int page, int size);

    PageResult<PaymentRecord> listByOrder(Long orderId, int page, int size);
}
