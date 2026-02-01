package com.dmitriev.i.oleg.mq.mover.config.properties;

import com.dmitriev.i.oleg.mq.mover.config.properties.model.QueuePair;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Getter
@Validated
@AllArgsConstructor
@ConfigurationProperties
public class Queues {
    @NotEmpty
    private final List<QueuePair> queues;
}
