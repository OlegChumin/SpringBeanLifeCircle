package org.example.springbeanlifecircle.demo.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import org.example.springbeanlifecircle.SpringBeanLifeCircleApplication;
import org.example.springbeanlifecircle.demo.lifecycle.beans.PrototypeTask;
import org.example.springbeanlifecircle.demo.lifecycle.beans.PrototypeTaskManager;
import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

class PrototypeLifecycleTest {

    @Test
    void prototypeDestroyShouldNotRunAutomaticallyOnContextClose() {
        LifecycleLog.reset();

        ConfigurableApplicationContext context = new SpringApplicationBuilder(SpringBeanLifeCircleApplication.class)
                .properties(
                        "demo.runners.enabled=false",
                        "spring.main.web-application-type=none")
                .run();

        long basePreDestroyEvents = LifecycleLog.countContaining("PROTO-PRE");
        long baseDestroyEvents = LifecycleLog.countContaining("PROTO-DESTROY");

        PrototypeTaskManager manager = context.getBean(PrototypeTaskManager.class);
        PrototypeTask task = manager.createTask();
        task.execute("test");

        PrototypeTask manuallyDestroyedTask = manager.createTask();
        manuallyDestroyedTask.execute("manual-destroy");
        manager.destroyManually(manuallyDestroyedTask);

        long destroyEventsBeforeClose = LifecycleLog.countContaining("PROTO-PRE");
        context.close();
        long destroyEventsAfterClose = LifecycleLog.countContaining("PROTO-PRE");

        assertThat(destroyEventsBeforeClose).isEqualTo(basePreDestroyEvents + 1);
        assertThat(destroyEventsAfterClose).isEqualTo(basePreDestroyEvents + 1);
        assertThat(LifecycleLog.countContaining("PROTO-DESTROY")).isEqualTo(baseDestroyEvents + 1);
    }
}
