package com.community.groupbuy.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.community.groupbuy.domain.PaymentChannel;
import com.community.groupbuy.domain.PaymentStatus;
import com.community.groupbuy.mapper.PaymentRecordMapper;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.PaymentRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MockPaymentService implements PaymentService {
    private final PaymentRecordMapper paymentRecordMapper;

    public MockPaymentService(PaymentRecordMapper paymentRecordMapper) {
        this.paymentRecordMapper = paymentRecordMapper;
    }

    @Override
    @Transactional
    public PaymentRecord payWithMockChannel(Order order, BigDecimal amount) {
        PaymentRecord record = new PaymentRecord(
                null,
                order.getId(),
                order.getUserId(),
                amount,
                order.getPaymentType(),
                PaymentChannel.MOCK,
                PaymentStatus.SUCCESS,
                LocalDateTime.now()
        );
        paymentRecordMapper.insert(record);
        return record;
    }

    @Override
    public List<PaymentRecord> list() {
        return paymentRecordMapper.selectList(null);
    }

    @Override
    public List<PaymentRecord> listByOrder(Long orderId) {
        return paymentRecordMapper.selectList(Wrappers.<PaymentRecord>lambdaQuery()
                .eq(PaymentRecord::getOrderId, orderId));
    }
}
