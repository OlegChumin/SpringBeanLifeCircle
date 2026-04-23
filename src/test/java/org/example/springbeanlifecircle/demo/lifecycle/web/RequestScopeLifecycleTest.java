package org.example.springbeanlifecircle.demo.lifecycle.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

@SpringBootTest(properties = "demo.runners.enabled=false")
@AutoConfigureMockMvc
class RequestScopeLifecycleTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void resetLog() {
        LifecycleLog.reset();
    }

    @Test
    void requestScopeShouldCreateSeparateTargetPerHttpRequest() throws Exception {
        MvcResult first = mockMvc.perform(get("/demo/request-scope"))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult second = mockMvc.perform(get("/demo/request-scope"))
                .andExpect(status().isOk())
                .andReturn();

        String firstBody = first.getResponse().getContentAsString();
        String secondBody = second.getResponse().getContentAsString();

        String firstRequestId = JsonPath.read(firstBody, "$.requestId");
        String secondRequestId = JsonPath.read(secondBody, "$.requestId");
        String proxyClass = JsonPath.read(firstBody, "$.proxyClass");

        assertThat(firstRequestId).isNotEqualTo(secondRequestId);
        assertThat(proxyClass).contains("SpringCGLIB");
        assertThat(LifecycleLog.countContaining("REQUEST-POST")).isEqualTo(2);
    }
}
