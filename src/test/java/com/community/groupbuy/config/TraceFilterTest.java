package com.community.groupbuy.config;

import com.community.groupbuy.service.WechatPayNotifyParser;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class TraceFilterTest {

    @MockBean
    private WechatPayNotifyParser wechatPayNotifyParser;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldGenerateTraceIdWhenNotProvided() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", notNullValue()));
    }

    @Test
    void shouldPassThroughProvidedTraceId() throws Exception {
        String incoming = "abc12345";
        mockMvc.perform(get("/actuator/health")
                        .header("X-Request-Id", incoming))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", incoming));
    }
}