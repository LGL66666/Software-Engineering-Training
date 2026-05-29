package com.community.groupbuy.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.PaymentChannel;
import com.community.groupbuy.domain.PaymentStatus;
import com.community.groupbuy.mapper.PaymentRecordMapper;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.PaymentRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
        return recordSuccessfulPayment(order, amount, PaymentChannel.MOCK, null, null);
    }

    @Override
    @Transactional
    public PaymentRecord recordSuccessfulPayment(
            Order order,
            BigDecimal amount,
            PaymentChannel channel,
            String outTradeNo,
            String transactionId
    ) {
        LocalDateTime now = LocalDateTime.now();
        PaymentRecord record = new PaymentRecord(
                null,
                order.getId(),
                order.getUserId(),
                amount,
                order.getPaymentType(),
                channel,
                PaymentStatus.SUCCESS,
                now,
                outTradeNo,
                transactionId,
                now
        );
        paymentRecordMapper.insert(record);
        return record;
    }

    @Override
    public PaymentRecord findByOutTradeNo(String outTradeNo) {
        if (outTradeNo == null || outTradeNo.isBlank()) {
            return null;
        }
        return paymentRecordMapper.selectOne(Wrappers.<PaymentRecord>lambdaQuery()
                .eq(PaymentRecord::getOutTradeNo, outTradeNo));
    }

    @Override
    public PageResult<PaymentRecord> listAll(int page, int size) {
        Page<PaymentRecord> mpPage = new Page<>(page, size);
        paymentRecordMapper.selectPage(mpPage, Wrappers.<PaymentRecord>lambdaQuery().orderByAsc(PaymentRecord::getId));
        return PageResult.from(mpPage);
    }

    @Override
    public PageResult<PaymentRecord> listByOrder(Long orderId, int page, int size) {
        Page<PaymentRecord> mpPage = new Page<>(page, size);
        paymentRecordMapper.selectPage(mpPage, Wrappers.<PaymentRecord>lambdaQuery()
                .eq(PaymentRecord::getOrderId, orderId)
                .orderByAsc(PaymentRecord::getId));
        return PageResult.from(mpPage);
    }
}
