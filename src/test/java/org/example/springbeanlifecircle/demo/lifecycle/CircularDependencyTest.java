package org.example.springbeanlifecircle.demo.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import org.example.springbeanlifecircle.demo.lifecycle.circular.CircularDependencyShowcase;
import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

class CircularDependencyTest {

    @Test
    void circularDependencyShouldBeRejectedInSpringBoot3StyleSetup() {
        LifecycleLog.reset();

        new CircularDependencyShowcase().runDemo();

        assertThat(LifecycleLog.snapshot())
                .anyMatch(event -> event.contains("CIRCULAR-FAIL"));
    }
}
