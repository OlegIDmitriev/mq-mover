package com.dmitriev.i.oleg.mq.mover.config.properties;

import com.dmitriev.i.oleg.mq.mover.config.properties.model.BrokerProperties;
import com.dmitriev.i.oleg.mq.mover.config.properties.model.BrokerType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Validated
@AllArgsConstructor
@ConfigurationProperties("brokers.source")
public class SourceBroker implements BrokerProperties {
    private final BrokerType type;
    private final String url;
    private final String username;
    private final String password;
    private final String port;
    private final String manager;
    private final String channel;
}
