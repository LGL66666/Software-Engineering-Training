package com.community.groupbuy.service;

import com.community.groupbuy.dto.WechatPayNotifyData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class OrderFlowTest {
    private static final String JSON = "application/json";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WechatPayNotifyParser wechatPayNotifyParser;

    @Test
    void fullOrderFlowCanRunWithH2() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        String leaderToken = login("leader", "leader123");

        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        setCommissionRule(adminToken, productId);

        MvcResult orderResult = mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": 2,
                                  "paymentType": "FULL"
                                }
                                """.formatted(activityId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING_PAYMENT"))
                .andReturn();
        JsonNode order = data(orderResult);
        Long orderId = order.get("id").asLong();
        String verifyCode = order.get("verifyCode").asText();

        mockMvc.perform(post("/api/user/orders/{orderId}/pay", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"))
                .andExpect(jsonPath("$.data.paidAmount").value(comparesEqualTo(198.00)));

        mockMvc.perform(get("/api/user/orders/{orderId}/payments", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].amount").value(comparesEqualTo(198.00)))
                .andExpect(jsonPath("$.data.records[0].channel").value("MOCK"));

        mockMvc.perform(post("/api/leader/orders/{orderId}/verify", orderId)
                        .header("Authorization", bearer(leaderToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "verifyCode": "%s"
                                }
                                """.formatted(verifyCode)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("VERIFIED"));

        mockMvc.perform(post("/api/admin/commissions/settle")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].status").value("SETTLED"));

        mockMvc.perform(get("/api/leader/10/orders")
                        .param("status", "COMPLETED")
                        .header("Authorization", bearer(leaderToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].status").value("COMPLETED"));
    }

    @Test
    void depositBalanceOrderRequiresTwoPayments() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);

        MvcResult orderResult = mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": 1,
                                  "paymentType": "DEPOSIT_BALANCE"
                                }
                                """.formatted(activityId)))
                .andExpect(status().isOk())
                .andReturn();
        Long orderId = data(orderResult).get("id").asLong();

        mockMvc.perform(post("/api/user/orders/{orderId}/pay", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DEPOSIT_PAID"))
                .andExpect(jsonPath("$.data.paidAmount").value(comparesEqualTo(19.80)));

        mockMvc.perform(post("/api/user/orders/{orderId}/pay", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"))
                .andExpect(jsonPath("$.data.paidAmount").value(comparesEqualTo(99.00)));

        mockMvc.perform(get("/api/user/orders/{orderId}/payments", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(2)))
                .andExpect(jsonPath("$.data.records[0].amount").value(comparesEqualTo(19.80)))
                .andExpect(jsonPath("$.data.records[1].amount").value(comparesEqualTo(79.20)));
    }

    @Test
    void protectedApisRejectMissingOrWrongRoleTokens() throws Exception {
        String userToken = login("user", "user123");
        String otherUserToken = login("other", "other123");
        String adminToken = login("admin", "admin123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);

        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));

        mockMvc.perform(get("/api/admin/products")
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        mockMvc.perform(get("/api/user/101/orders")
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        MvcResult orderResult = mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": 1,
                                  "paymentType": "FULL"
                                }
                                """.formatted(activityId)))
                .andExpect(status().isOk())
                .andReturn();
        Long orderId = data(orderResult).get("id").asLong();

        mockMvc.perform(post("/api/user/orders/{orderId}/pay", orderId)
                        .header("Authorization", bearer(otherUserToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void pendingOrderCanBeCancelled() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);

        Long orderId = createOrder(userToken, activityId, 1, "FULL");

        mockMvc.perform(post("/api/user/orders/{orderId}/cancel", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));

        mockMvc.perform(get("/api/admin/orders")
                        .param("status", "CANCELLED")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].id").value(orderId));
    }

    @Test
    void paidOrderCanRequestAndApproveRefund() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        Long orderId = createOrder(userToken, activityId, 1, "FULL");

        mockMvc.perform(post("/api/user/orders/{orderId}/pay", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        MvcResult refundResult = mockMvc.perform(post("/api/user/orders/{orderId}/refund", orderId)
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "reason": "Changed plan"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REQUESTED"))
                .andExpect(jsonPath("$.data.amount").value(comparesEqualTo(99.00)))
                .andReturn();
        Long refundId = data(refundResult).get("id").asLong();

        mockMvc.perform(get("/api/user/100/refunds")
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].orderId").value(orderId));

        mockMvc.perform(post("/api/admin/refunds/{refundId}/approve", refundId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(get("/api/admin/orders")
                        .param("status", "REFUNDED")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].id").value(orderId));
    }

    @Test
    void productShelfAndActivityLimitsAreEnforced() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId, 1);

        mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": 2,
                                  "paymentType": "FULL"
                                }
                                """.formatted(activityId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(put("/api/admin/products/{productId}/status", productId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "status": "OFF_SHELF"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OFF_SHELF"));

        mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": 1,
                                  "paymentType": "FULL"
                                }
                                """.formatted(activityId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void adminCanCloseActivityDurably() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);

        mockMvc.perform(post("/api/admin/activities/{activityId}/close", activityId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": 1,
                                  "paymentType": "FULL"
                                }
                                """.formatted(activityId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void cancelTimeoutEndpointIsAccessible() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        createOrder(userToken, activityId, 1, "FULL");

        mockMvc.perform(post("/api/admin/orders/cancel-timeout")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void reversedCommissionsNotSettled() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        setCommissionRule(adminToken, productId);
        Long orderId = createOrder(userToken, activityId, 1, "FULL");

        mockMvc.perform(post("/api/user/orders/{orderId}/pay", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        MvcResult refundResult = mockMvc.perform(post("/api/user/orders/{orderId}/refund", orderId)
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("{\"reason\": \"test\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Long refundId = data(refundResult).get("id").asLong();

        mockMvc.perform(post("/api/admin/refunds/{refundId}/approve", refundId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/admin/commissions/settle")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void wechatNotifyCanMarkFullOrderPaid() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        Long orderId = createOrder(userToken, activityId, 1, "FULL");
        whenWechatNotify(orderId, "GB-" + orderId + "-full", "wx-full-1", "99.00");

        postWechatNotify()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));

        mockMvc.perform(get("/api/admin/orders")
                        .param("status", "PAID")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].id").value(orderId));

        mockMvc.perform(get("/api/user/orders/{orderId}/payments", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].channel").value("WECHAT"))
                .andExpect(jsonPath("$.data.records[0].outTradeNo").value("GB-" + orderId + "-full"));
    }

    @Test
    void wechatNotifyCanCompleteDepositBalanceOrderInTwoPayments() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        Long orderId = createOrder(userToken, activityId, 1, "DEPOSIT_BALANCE");

        whenWechatNotify(orderId, "GB-" + orderId + "-deposit", "wx-deposit-1", "19.80");
        postWechatNotify()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
        mockMvc.perform(get("/api/admin/orders")
                        .param("status", "DEPOSIT_PAID")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(orderId));

        whenWechatNotify(orderId, "GB-" + orderId + "-balance", "wx-balance-1", "79.20");
        postWechatNotify()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
        mockMvc.perform(get("/api/admin/orders")
                        .param("status", "PAID")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(orderId));

        mockMvc.perform(get("/api/user/orders/{orderId}/payments", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(2)))
                .andExpect(jsonPath("$.data.records[0].channel").value("WECHAT"))
                .andExpect(jsonPath("$.data.records[1].channel").value("WECHAT"));
    }

    @Test
    void duplicateWechatNotifyIsIdempotent() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        setCommissionRule(adminToken, productId);
        Long orderId = createOrder(userToken, activityId, 1, "FULL");
        whenWechatNotify(orderId, "GB-" + orderId + "-full", "wx-full-dup", "99.00");

        postWechatNotify().andExpect(jsonPath("$.code").value("SUCCESS"));
        postWechatNotify().andExpect(jsonPath("$.code").value("SUCCESS"));

        mockMvc.perform(get("/api/user/orders/{orderId}/payments", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(1)));
        mockMvc.perform(get("/api/admin/commissions")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(6)));
    }

    @Test
    void invalidWechatNotifyDoesNotAdvanceOrder() throws Exception {
        String adminToken = login("admin", "admin123");
        String userToken = login("user", "user123");
        Long productId = createProduct(adminToken);
        Long activityId = createActivity(adminToken, productId);
        Long orderId = createOrder(userToken, activityId, 1, "FULL");
        whenWechatNotify(orderId, "GB-" + orderId + "-bad", "wx-bad-1", "1.23");

        postWechatNotify()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("FAIL"));

        mockMvc.perform(get("/api/admin/orders")
                        .param("status", "PENDING_PAYMENT")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].id").value(orderId));
        mockMvc.perform(get("/api/user/orders/{orderId}/payments", orderId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records", hasSize(0)));
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        return data(result).get("token").asText();
    }

    private Long createProduct(String adminToken) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/admin/products")
                        .header("Authorization", bearer(adminToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "name": "Apple Gift Box",
                                  "price": 99.00,
                                  "stock": 100
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return data(result).get("id").asLong();
    }

    private Long createActivity(String adminToken, Long productId) throws Exception {
        return createActivity(adminToken, productId, null);
    }

    private Long createActivity(String adminToken, Long productId, Integer limitPerUser) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/admin/activities")
                        .header("Authorization", bearer(adminToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "productId": %d,
                                  "title": "Community Apple Group Buy",
                                  "description": "Fresh fruit activity",
                                  "limitPerUser": %s,
                                  "minGroupSize": 10,
                                  "startAt": "2026-01-01T09:00:00",
                                  "endAt": "2099-12-31T23:59:59"
                                }
                                """.formatted(productId, limitPerUser == null ? "null" : limitPerUser.toString())))
                .andExpect(status().isOk())
                .andReturn();
        return data(result).get("id").asLong();
    }

    private Long createOrder(String userToken, Long activityId, int quantity, String paymentType) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/user/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "leaderId": 10,
                                  "activityId": %d,
                                  "quantity": %d,
                                  "paymentType": "%s"
                                }
                                """.formatted(activityId, quantity, paymentType)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        return data(result).get("id").asLong();
    }

    private void setCommissionRule(String adminToken, Long productId) throws Exception {
        mockMvc.perform(put("/api/admin/commission-rules/{productId}", productId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(JSON)
                        .content("""
                                {
                                  "rate": 0.08
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    private void whenWechatNotify(Long orderId, String outTradeNo, String transactionId, String amount) {
        when(wechatPayNotifyParser.parse(anyString(), any()))
                .thenReturn(new WechatPayNotifyData(
                        outTradeNo,
                        transactionId,
                        "SUCCESS",
                        new BigDecimal(amount),
                        orderId.toString()
                ));
    }

    private org.springframework.test.web.servlet.ResultActions postWechatNotify() throws Exception {
        return mockMvc.perform(post("/api/pay/wechat/notify")
                .contentType(JSON)
                .header("Wechatpay-Timestamp", "1700000000")
                .header("Wechatpay-Nonce", "nonce")
                .header("Wechatpay-Signature", "signature")
                .header("Wechatpay-Serial", "serial")
                .content("{}"));
    }

    private JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
