package com.community.groupbuy.controller;

import com.community.groupbuy.common.ApiResponse;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.UserRole;
import com.community.groupbuy.dto.OrderCreateRequest;
import com.community.groupbuy.dto.RefundRequest;
import com.community.groupbuy.model.GroupActivity;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.model.PaymentRecord;
import com.community.groupbuy.model.RefundRecord;
import com.community.groupbuy.security.AuthContext;
import com.community.groupbuy.service.ActivityService;
import com.community.groupbuy.service.OrderService;
import com.community.groupbuy.service.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final ActivityService activityService;
    private final OrderService orderService;
    private final PaymentService paymentService;

    public UserController(ActivityService activityService, OrderService orderService, PaymentService paymentService) {
        this.activityService = activityService;
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    @GetMapping("/activities")
    public ApiResponse<PageResult<GroupActivity>> listRunningActivities(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        AuthContext.requireRole(UserRole.USER);
        return ApiResponse.ok(activityService.listRunning(page, size));
    }

    @PostMapping("/orders")
    public ApiResponse<Order> createOrder(@RequestBody OrderCreateRequest request) {
        AuthContext.requireRole(UserRole.USER);
        request.setUserId(AuthContext.getRequired().getId());
        return ApiResponse.ok(orderService.create(request));
    }

    @PostMapping("/orders/{orderId}/pay")
    public ApiResponse<Order> payOrder(@PathVariable Long orderId) {
        AuthContext.requireRole(UserRole.USER);
        return ApiResponse.ok(orderService.pay(orderId, AuthContext.getRequired().getId()));
    }

    @PostMapping("/orders/{orderId}/cancel")
    public ApiResponse<Order> cancelOrder(@PathVariable Long orderId) {
        AuthContext.requireRole(UserRole.USER);
        return ApiResponse.ok(orderService.cancel(orderId, AuthContext.getRequired().getId()));
    }

    @PostMapping("/orders/{orderId}/refund")
    public ApiResponse<RefundRecord> requestRefund(
            @PathVariable Long orderId,
            @RequestBody(required = false) RefundRequest request
    ) {
        AuthContext.requireRole(UserRole.USER);
        return ApiResponse.ok(orderService.requestRefund(orderId, AuthContext.getRequired().getId(), request));
    }

    @GetMapping("/{userId}/orders")
    public ApiResponse<PageResult<Order>> listUserOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        AuthContext.requireRole(UserRole.USER);
        AuthContext.requireSelf(userId);
        return ApiResponse.ok(orderService.listByUser(userId, page, size));
    }

    @GetMapping("/orders/{orderId}/payments")
    public ApiResponse<PageResult<PaymentRecord>> listOrderPayments(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        AuthContext.requireRole(UserRole.USER);
        Order order = orderService.getRequired(orderId);
        AuthContext.requireSelf(order.getUserId());
        return ApiResponse.ok(paymentService.listByOrder(orderId, page, size));
    }

    @GetMapping("/{userId}/refunds")
    public ApiResponse<PageResult<RefundRecord>> listUserRefunds(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        AuthContext.requireRole(UserRole.USER);
        AuthContext.requireSelf(userId);
        return ApiResponse.ok(orderService.listRefundsByUser(userId, page, size));
    }
}
