package com.dmitriev.i.oleg.mq.mover.config.properties;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Validated
@AllArgsConstructor
@ConfigurationProperties("options")
public class Options {
    @PositiveOrZero
    private final long receiveTimeoutMs;
    @Positive
    private final int commitBatchSize;
    private boolean cloneMessageForTargetBroker;
}
