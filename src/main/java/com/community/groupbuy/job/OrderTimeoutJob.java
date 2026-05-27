package com.community.groupbuy.job;

import com.community.groupbuy.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderTimeoutJob {
    private final OrderService orderService;
    private final int timeoutMinutes;

    public OrderTimeoutJob(OrderService orderService,
                           @Value("${group-buy.order.timeout-minutes:30}") int timeoutMinutes) {
        this.orderService = orderService;
        this.timeoutMinutes = timeoutMinutes;
    }

    public int cancelTimeoutOrders() {
        return orderService.cancelTimeoutOrders(timeoutMinutes);
    }
}
