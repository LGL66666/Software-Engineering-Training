package com.community.groupbuy.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuy.common.BizException;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.ActivityStatus;
import com.community.groupbuy.domain.OrderStateMachine;
import com.community.groupbuy.domain.OrderStatus;
import com.community.groupbuy.domain.PaymentChannel;
import com.community.groupbuy.domain.PaymentStatus;
import com.community.groupbuy.domain.PaymentType;
import com.community.groupbuy.domain.RefundStatus;
import com.community.groupbuy.dto.OrderCreateRequest;
import com.community.groupbuy.dto.RefundRequest;
import com.community.groupbuy.dto.VerifyRequest;
import com.community.groupbuy.mapper.OrderMapper;
import com.community.groupbuy.mapper.RefundRecordMapper;
import com.community.groupbuy.model.GroupActivity;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.Product;
import com.community.groupbuy.model.RefundRecord;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private static final BigDecimal DEFAULT_DEPOSIT_RATE = new BigDecimal("0.20");

    private final ActivityService activityService;
    private final ProductService productService;
    private final CommissionService commissionService;
    private final PaymentService paymentService;
    private final OrderMapper orderMapper;
    private final RefundRecordMapper refundRecordMapper;

    public OrderService(
            ActivityService activityService,
            ProductService productService,
            CommissionService commissionService,
            PaymentService paymentService,
            OrderMapper orderMapper,
            RefundRecordMapper refundRecordMapper
    ) {
        this.activityService = activityService;
        this.productService = productService;
        this.commissionService = commissionService;
        this.paymentService = paymentService;
        this.orderMapper = orderMapper;
        this.refundRecordMapper = refundRecordMapper;
    }

    @Transactional
    public synchronized Order create(OrderCreateRequest request) {
        if (request.getUserId() == null) {
            throw new BizException("User id is required");
        }
        if (request.getLeaderId() == null) {
            throw new BizException("Leader id is required");
        }
        if (request.getActivityId() == null) {
            throw new BizException("Activity id is required");
        }
        int quantity = request.getQuantity() == null ? 1 : request.getQuantity();
        if (quantity <= 0) {
            throw new BizException("Quantity must be greater than 0");
        }

        GroupActivity activity = activityService.getRequired(request.getActivityId());
        if (activity.getStatus() != ActivityStatus.RUNNING) {
            throw new BizException("Activity is not running");
        }

        Product product = productService.getRequired(activity.getProductId());
        if (activity.getLimitPerUser() != null && quantity > activity.getLimitPerUser()) {
            throw new BizException("Quantity exceeds activity limit per user");
        }
        productService.reduceStock(product.getId(), quantity);

        PaymentType paymentType = request.getPaymentType() == null ? PaymentType.FULL : request.getPaymentType();
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal depositAmount = paymentType == PaymentType.DEPOSIT_BALANCE
                ? totalAmount.multiply(DEFAULT_DEPOSIT_RATE).setScale(2, RoundingMode.HALF_UP)
                : totalAmount;

        Order order = new Order(
                null,
                request.getUserId(),
                request.getLeaderId(),
                activity.getId(),
                product.getId(),
                quantity,
                paymentType,
                totalAmount,
                depositAmount
        );
        orderMapper.insert(order);
        return order;
    }

    @Transactional
    public synchronized Order pay(Long orderId) {
        Order order = getRequired(orderId);
        return pay(order, null);
    }

    @Transactional
    public synchronized Order pay(Long orderId, Long userId) {
        Order order = getRequired(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new BizException("User does not match order");
        }
        return pay(order, userId);
    }

    private Order pay(Order order, Long userId) {
        return applySuccessfulPayment(order.getId(), expectedPaymentAmount(order), PaymentChannel.MOCK, null, null);
    }

    @Transactional
    public synchronized Order applySuccessfulPayment(
            Long orderId,
            BigDecimal amount,
            PaymentChannel channel,
            String outTradeNo,
            String transactionId
    ) {
        Order order = getRequired(orderId);
        if (outTradeNo != null && !outTradeNo.isBlank()) {
            var existing = paymentService.findByOutTradeNo(outTradeNo);
            if (existing != null) {
                if (!existing.getOrderId().equals(orderId)) {
                    throw new BizException("Payment notification does not match order");
                }
                if (existing.getStatus() == PaymentStatus.SUCCESS) {
                    return order;
                }
            }
        }

        OrderStatus nextStatus = OrderStateMachine.nextAfterPayment(order.getStatus(), order.getPaymentType());
        BigDecimal expectedAmount = expectedPaymentAmount(order);
        if (amount == null || expectedAmount.compareTo(amount.setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new BizException("Payment amount does not match order");
        }

        if (nextStatus == OrderStatus.PAID) {
            order.setPaidAmount(order.getTotalAmount());
        } else if (nextStatus == OrderStatus.DEPOSIT_PAID) {
            order.setPaidAmount(order.getDepositAmount());
        } else {
            throw new BizException("Current order status does not allow payment");
        }
        paymentService.recordSuccessfulPayment(order, expectedAmount, channel, outTradeNo, transactionId);
        order.setStatus(nextStatus);
        orderMapper.updateById(order);
        if (nextStatus == OrderStatus.PAID) {
            commissionService.createPending(order);
        }
        return order;
    }

    private BigDecimal expectedPaymentAmount(Order order) {
        OrderStatus nextStatus = OrderStateMachine.nextAfterPayment(order.getStatus(), order.getPaymentType());
        if (nextStatus == OrderStatus.PAID) {
            return order.getTotalAmount().subtract(order.getPaidAmount()).setScale(2, RoundingMode.HALF_UP);
        }
        if (nextStatus == OrderStatus.DEPOSIT_PAID) {
            return order.getDepositAmount().setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public synchronized Order verify(Long orderId, VerifyRequest request) {
        Order order = getRequired(orderId);
        OrderStatus nextStatus = OrderStateMachine.nextAfterVerification(order.getStatus());
        if (!order.getLeaderId().equals(request.getLeaderId())) {
            throw new BizException("Leader does not match order");
        }
        if (!order.getVerifyCode().equals(request.getVerifyCode())) {
            throw new BizException("Verify code is incorrect");
        }
        order.setStatus(nextStatus);
        orderMapper.updateById(order);
        commissionService.markSettleable(order.getId());
        return order;
    }

    @Transactional
    public synchronized Order cancel(Long orderId, Long userId) {
        Order order = getRequired(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new BizException("User does not match order");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BizException("Only pending payment orders can be cancelled");
        }
        productService.restoreStock(order.getProductId(), order.getQuantity());
        order.setStatus(OrderStatus.CANCELLED);
        orderMapper.updateById(order);
        return order;
    }

    @Transactional
    public synchronized RefundRecord requestRefund(Long orderId, Long userId, RefundRequest request) {
        Order order = getRequired(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new BizException("User does not match order");
        }
        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.DEPOSIT_PAID) {
            throw new BizException("Only paid orders can request refund");
        }
        RefundRecord existing = refundRecordMapper.selectOne(Wrappers.<RefundRecord>lambdaQuery()
                .eq(RefundRecord::getOrderId, orderId));
        if (existing != null) {
            return existing;
        }
        order.setStatus(OrderStatus.REFUND_REQUESTED);
        orderMapper.updateById(order);
        RefundRecord record = new RefundRecord(
                null,
                order.getId(),
                order.getUserId(),
                order.getPaidAmount(),
                RefundStatus.REQUESTED,
                request == null ? null : request.getReason()
        );
        refundRecordMapper.insert(record);
        return record;
    }

    @Transactional
    public synchronized RefundRecord approveRefund(Long refundId) {
        RefundRecord record = refundRecordMapper.selectById(refundId);
        if (record == null) {
            throw new BizException("Refund record not found");
        }
        if (record.getStatus() == RefundStatus.APPROVED) {
            return record;
        }
        Order order = getRequired(record.getOrderId());
        productService.restoreStock(order.getProductId(), order.getQuantity());
        commissionService.reverseCommission(order.getId());
        order.setStatus(OrderStatus.REFUNDED);
        orderMapper.updateById(order);
        record.setStatus(RefundStatus.APPROVED);
        record.setApprovedAt(LocalDateTime.now());
        refundRecordMapper.updateById(record);
        return record;
    }

    public Order getRequired(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("Order not found");
        }
        return order;
    }

    public PageResult<Order> listByStatus(OrderStatus status, int page, int size) {
        Page<Order> mpPage = new Page<>(page, size);
        var wrapper = Wrappers.<Order>lambdaQuery();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        orderMapper.selectPage(mpPage, wrapper);
        return PageResult.from(mpPage);
    }

    public PageResult<Order> listByUser(Long userId, int page, int size) {
        Page<Order> mpPage = new Page<>(page, size);
        orderMapper.selectPage(mpPage, Wrappers.<Order>lambdaQuery()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt));
        return PageResult.from(mpPage);
    }

    public PageResult<Order> listByLeaderAndStatus(Long leaderId, OrderStatus status, int page, int size) {
        Page<Order> mpPage = new Page<>(page, size);
        var wrapper = Wrappers.<Order>lambdaQuery()
                .eq(Order::getLeaderId, leaderId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        orderMapper.selectPage(mpPage, wrapper);
        return PageResult.from(mpPage);
    }

    public PageResult<RefundRecord> listRefunds(int page, int size) {
        Page<RefundRecord> mpPage = new Page<>(page, size);
        refundRecordMapper.selectPage(mpPage, Wrappers.<RefundRecord>lambdaQuery().orderByDesc(RefundRecord::getId));
        return PageResult.from(mpPage);
    }

    public PageResult<RefundRecord> listRefundsByUser(Long userId, int page, int size) {
        Page<RefundRecord> mpPage = new Page<>(page, size);
        refundRecordMapper.selectPage(mpPage, Wrappers.<RefundRecord>lambdaQuery()
                .eq(RefundRecord::getUserId, userId)
                .orderByDesc(RefundRecord::getId));
        return PageResult.from(mpPage);
    }

    @Transactional
    public int cancelTimeoutOrders(int timeoutMinutes) {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(timeoutMinutes);
        List<Order> timeoutOrders = orderMapper.selectList(Wrappers.<Order>lambdaQuery()
                .eq(Order::getStatus, OrderStatus.PENDING_PAYMENT)
                .lt(Order::getCreatedAt, deadline));
        int count = 0;
        for (Order order : timeoutOrders) {
            productService.restoreStock(order.getProductId(), order.getQuantity());
            order.setStatus(OrderStatus.CANCELLED);
            orderMapper.updateById(order);
            count++;
        }
        return count;
    }
}
