package com.community.groupbuy.controller;

import com.community.groupbuy.common.ApiResponse;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.OrderStatus;
import com.community.groupbuy.domain.UserRole;
import com.community.groupbuy.dto.VerifyRequest;
import com.community.groupbuy.model.CommissionRecord;
import com.community.groupbuy.model.Order;
import com.community.groupbuy.security.AuthContext;
import com.community.groupbuy.service.CommissionService;
import com.community.groupbuy.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leader")
public class LeaderController {
    private final OrderService orderService;
    private final CommissionService commissionService;

    public LeaderController(OrderService orderService, CommissionService commissionService) {
        this.orderService = orderService;
        this.commissionService = commissionService;
    }

    @GetMapping("/{leaderId}/orders")
    public ApiResponse<PageResult<Order>> listLeaderOrders(
            @PathVariable Long leaderId,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        AuthContext.requireRole(UserRole.LEADER);
        AuthContext.requireSelf(leaderId);
        return ApiResponse.ok(orderService.listByLeaderAndStatus(leaderId, status, page, size));
    }

    @PostMapping("/orders/{orderId}/verify")
    public ApiResponse<Order> verifyOrder(@PathVariable Long orderId, @RequestBody VerifyRequest request) {
        AuthContext.requireRole(UserRole.LEADER);
        request.setLeaderId(AuthContext.getRequired().getId());
        return ApiResponse.ok(orderService.verify(orderId, request));
    }

    @GetMapping("/{leaderId}/commissions")
    public ApiResponse<PageResult<CommissionRecord>> listLeaderCommissions(
            @PathVariable Long leaderId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        AuthContext.requireRole(UserRole.LEADER);
        AuthContext.requireSelf(leaderId);
        return ApiResponse.ok(commissionService.listByLeader(leaderId, page, size));
    }
}
