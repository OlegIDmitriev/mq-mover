package com.dmitriev.i.oleg.mq.mover.config.properties.model;

public interface BrokerProperties {
    BrokerType getType();
    String getUrl();
    String getUsername();
    String getPassword();
    String getPort();
    String getChannel();
    String getManager();
}
