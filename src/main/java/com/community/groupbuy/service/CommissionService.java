package com.community.groupbuy.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuy.common.BizException;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.CommissionStatus;
import com.community.groupbuy.domain.OrderStateMachine;
import com.community.groupbuy.dto.CommissionRuleRequest;
import com.community.groupbuy.mapper.CommissionRecordMapper;
import com.community.groupbuy.mapper.CommissionRuleMapper;
import com.community.groupbuy.mapper.OrderMapper;
import com.community.groupbuy.model.CommissionRecord;
import com.community.groupbuy.model.CommissionRule;
import com.community.groupbuy.model.Order;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommissionService {
    private final CommissionRuleMapper ruleMapper;
    private final CommissionRecordMapper recordMapper;
    private final OrderMapper orderMapper;

    public CommissionService(CommissionRuleMapper ruleMapper, CommissionRecordMapper recordMapper, OrderMapper orderMapper) {
        this.ruleMapper = ruleMapper;
        this.recordMapper = recordMapper;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public CommissionRule setRule(Long productId, CommissionRuleRequest request) {
        if (productId == null) {
            throw new BizException("Product id is required");
        }
        if (request.getRate() == null
                || request.getRate().compareTo(BigDecimal.ZERO) < 0
                || request.getRate().compareTo(BigDecimal.ONE) > 0) {
            throw new BizException("Commission rate must be between 0 and 1");
        }
        CommissionRule rule = new CommissionRule(productId, request.getRate());
        if (ruleMapper.selectById(productId) == null) {
            ruleMapper.insert(rule);
        } else {
            ruleMapper.updateById(rule);
        }
        return rule;
    }

    @Transactional
    public CommissionRecord createPending(Order order) {
        CommissionRecord existing = recordMapper.selectOne(Wrappers.<CommissionRecord>lambdaQuery()
                .eq(CommissionRecord::getOrderId, order.getId()));
        if (existing != null) {
            return existing;
        }
        CommissionRule rule = ruleMapper.selectById(order.getProductId());
        if (rule == null) {
            rule = new CommissionRule(order.getProductId(), new BigDecimal("0.05"));
        }
        BigDecimal amount = order.getTotalAmount()
                .multiply(rule.getRate())
                .setScale(2, RoundingMode.HALF_UP);
        CommissionRecord record = new CommissionRecord(null, order.getId(), order.getLeaderId(), amount);
        recordMapper.insert(record);
        return record;
    }

    @Transactional
    public void markSettleable(Long orderId) {
        CommissionRecord record = recordMapper.selectOne(Wrappers.<CommissionRecord>lambdaQuery()
                .eq(CommissionRecord::getOrderId, orderId));
        if (record == null) {
            throw new BizException("Commission record not found");
        }
        record.setStatus(CommissionStatus.SETTLEABLE);
        recordMapper.updateById(record);
    }

    @Transactional
    public void reverseCommission(Long orderId) {
        CommissionRecord record = recordMapper.selectOne(Wrappers.<CommissionRecord>lambdaQuery()
                .eq(CommissionRecord::getOrderId, orderId));
        if (record == null) {
            return;
        }
        if (record.getStatus() == CommissionStatus.REVERSED) {
            return;
        }
        record.setStatus(CommissionStatus.REVERSED);
        record.setReversedAt(LocalDateTime.now());
        recordMapper.updateById(record);
    }

    @Transactional
    public List<CommissionRecord> settleAllSettleable() {
        LocalDateTime now = LocalDateTime.now();
        List<CommissionRecord> settleableRecords = recordMapper.selectList(Wrappers.<CommissionRecord>lambdaQuery()
                .eq(CommissionRecord::getStatus, CommissionStatus.SETTLEABLE));
        for (CommissionRecord record : settleableRecords) {
            int updated = recordMapper.update(null,
                    Wrappers.<CommissionRecord>lambdaUpdate()
                            .eq(CommissionRecord::getId, record.getId())
                            .eq(CommissionRecord::getStatus, CommissionStatus.SETTLEABLE)
                            .set(CommissionRecord::getStatus, CommissionStatus.SETTLED)
                            .set(CommissionRecord::getSettledAt, now));
            if (updated > 0) {
                record.setStatus(CommissionStatus.SETTLED);
                record.setSettledAt(now);
                completeOrderAfterSettlement(record.getOrderId());
            }
        }
        return settleableRecords;
    }

    private void completeOrderAfterSettlement(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        order.setStatus(OrderStateMachine.nextAfterCommissionSettlement(order.getStatus()));
        orderMapper.updateById(order);
    }

    public PageResult<CommissionRecord> list(int page, int size) {
        Page<CommissionRecord> mpPage = new Page<>(page, size);
        recordMapper.selectPage(mpPage, Wrappers.<CommissionRecord>lambdaQuery().orderByDesc(CommissionRecord::getId));
        return PageResult.from(mpPage);
    }

    public PageResult<CommissionRecord> listByLeader(Long leaderId, int page, int size) {
        Page<CommissionRecord> mpPage = new Page<>(page, size);
        recordMapper.selectPage(mpPage, Wrappers.<CommissionRecord>lambdaQuery()
                .eq(CommissionRecord::getLeaderId, leaderId)
                .orderByDesc(CommissionRecord::getId));
        return PageResult.from(mpPage);
    }
}
