package com.community.groupbuy.service;

import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.PaymentRecord;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    PaymentRecord payWithMockChannel(Order order, BigDecimal amount);

    List<PaymentRecord> list();

    List<PaymentRecord> listByOrder(Long orderId);
}
