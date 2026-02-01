package com.dmitriev.i.oleg.mq.mover.config.properties.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

@Getter
@Validated
public class QueuePair {
    @NotBlank
    private final String source;
    private final String target;

    public QueuePair(String source, String target) {
        this.source = source;
        this.target = StringUtils.hasLength(target) ? target : source;
    }
}
