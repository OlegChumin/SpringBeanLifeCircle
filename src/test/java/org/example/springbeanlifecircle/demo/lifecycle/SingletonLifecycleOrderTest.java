package org.example.springbeanlifecircle.demo.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import org.example.springbeanlifecircle.SpringBeanLifeCircleApplication;
import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

class SingletonLifecycleOrderTest {

    @Test
    void singletonBeanLifecycleShouldFollowExpectedOrder() {
        LifecycleLog.reset();

        ConfigurableApplicationContext context = new SpringApplicationBuilder(SpringBeanLifeCircleApplication.class)
                .properties(
                        "demo.runners.enabled=false",
                        "spring.main.web-application-type=none")
                .run();

        List<String> startupEvents = LifecycleLog.snapshot();
        assertOrder(startupEvents,
                "BFPP-START",
                "REPORT-CTOR",
                "REPORT-AWARE-NAME",
                "REPORT-POST",
                "REPORT-AFTER-PROPS",
                "REPORT-CUSTOM-INIT",
                "BPP-AFTER] reportGenerator after init",
                "REPORT-SMART-SINGLETON",
                "CTX-REFRESH");

        context.close();

        List<String> shutdownEvents = LifecycleLog.snapshot();
        assertOrder(shutdownEvents,
                "CTX-CLOSE",
                "DBPP] reportGenerator",
                "REPORT-PRE",
                "REPORT-DESTROY",
                "REPORT-CUSTOM-DESTROY");
    }

    private void assertOrder(List<String> events, String... tokens) {
        int previousIndex = -1;
        for (String token : tokens) {
            int currentIndex = indexOf(events, token);
            assertThat(currentIndex)
                    .as("Expected token '%s' to exist in events", token)
                    .isGreaterThan(previousIndex);
            previousIndex = currentIndex;
        }
    }

    private int indexOf(List<String> events, String token) {
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).contains(token)) {
                return i;
            }
        }
        return -1;
    }
}
