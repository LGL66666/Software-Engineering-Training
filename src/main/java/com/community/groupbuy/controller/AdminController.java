package com.community.groupbuy.controller;

import com.community.groupbuy.common.ApiResponse;
import com.community.groupbuy.domain.OrderStatus;
import com.community.groupbuy.domain.UserRole;
import com.community.groupbuy.domain.ProductStatus;
import com.community.groupbuy.dto.ActivityCreateRequest;
import com.community.groupbuy.dto.CommissionRuleRequest;
import com.community.groupbuy.dto.ProductCreateRequest;
import com.community.groupbuy.dto.ProductStatusRequest;
import com.community.groupbuy.model.CommissionRecord;
import com.community.groupbuy.model.CommissionRule;
import com.community.groupbuy.model.GroupActivity;
import com.community.groupbuy.model.PaymentRecord;
import com.community.groupbuy.model.Product;
import com.community.groupbuy.model.RefundRecord;
import com.community.groupbuy.service.ActivityService;
import com.community.groupbuy.service.CommissionService;
import com.community.groupbuy.service.OrderService;
import com.community.groupbuy.service.PaymentService;
import com.community.groupbuy.service.ProductService;
import com.community.groupbuy.security.AuthContext;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ProductService productService;
    private final ActivityService activityService;
    private final CommissionService commissionService;
    private final PaymentService paymentService;
    private final OrderService orderService;

    public AdminController(
            ProductService productService,
            ActivityService activityService,
            CommissionService commissionService,
            PaymentService paymentService,
            OrderService orderService
    ) {
        this.productService = productService;
        this.activityService = activityService;
        this.commissionService = commissionService;
        this.paymentService = paymentService;
        this.orderService = orderService;
    }

    @PostMapping("/products")
    public ApiResponse<Product> createProduct(@RequestBody ProductCreateRequest request) {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(productService.create(request));
    }

    @GetMapping("/products")
    public ApiResponse<List<Product>> listProducts() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(productService.list());
    }

    @PutMapping("/products/{productId}/status")
    public ApiResponse<Product> updateProductStatus(
            @PathVariable Long productId,
            @RequestBody ProductStatusRequest request
    ) {
        AuthContext.requireRole(UserRole.ADMIN);
        ProductStatus status = request.getStatus() == null ? ProductStatus.ON_SHELF : request.getStatus();
        return ApiResponse.ok(productService.updateStatus(productId, status));
    }

    @PostMapping("/activities")
    public ApiResponse<GroupActivity> createActivity(@RequestBody ActivityCreateRequest request) {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(activityService.create(request));
    }

    @GetMapping("/activities")
    public ApiResponse<List<GroupActivity>> listActivities() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(activityService.list());
    }

    @PostMapping("/activities/{activityId}/close")
    public ApiResponse<GroupActivity> closeActivity(@PathVariable Long activityId) {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(activityService.close(activityId));
    }

    @PutMapping("/commission-rules/{productId}")
    public ApiResponse<CommissionRule> setCommissionRule(
            @PathVariable Long productId,
            @RequestBody CommissionRuleRequest request
    ) {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(commissionService.setRule(productId, request));
    }

    @GetMapping("/commissions")
    public ApiResponse<List<CommissionRecord>> listCommissions() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(commissionService.list());
    }

    @PostMapping("/commissions/settle")
    public ApiResponse<List<CommissionRecord>> settleCommissions() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(commissionService.settleAllSettleable());
    }

    @PostMapping("/orders/cancel-timeout")
    public ApiResponse<Integer> cancelTimeoutOrders() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(orderService.cancelTimeoutOrders(30));
    }

    @GetMapping("/payments")
    public ApiResponse<List<PaymentRecord>> listPayments() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(paymentService.list());
    }

    @GetMapping("/orders")
    public ApiResponse<List<com.community.groupbuy.model.Order>> listOrders(
            @RequestParam(required = false) OrderStatus status
    ) {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(orderService.listByStatus(status));
    }

    @GetMapping("/refunds")
    public ApiResponse<List<RefundRecord>> listRefunds() {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(orderService.listRefunds());
    }

    @PostMapping("/refunds/{refundId}/approve")
    public ApiResponse<RefundRecord> approveRefund(@PathVariable Long refundId) {
        AuthContext.requireRole(UserRole.ADMIN);
        return ApiResponse.ok(orderService.approveRefund(refundId));
    }
}
