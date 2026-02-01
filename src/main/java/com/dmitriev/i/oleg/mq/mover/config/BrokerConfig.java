package com.dmitriev.i.oleg.mq.mover.config;

import com.dmitriev.i.oleg.mq.mover.config.properties.SourceBroker;
import com.dmitriev.i.oleg.mq.mover.config.properties.TargetBroker;
import com.dmitriev.i.oleg.mq.mover.config.properties.model.BrokerProperties;
import com.ibm.mq.jakarta.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.jakarta.wmq.common.CommonConstants;
import com.rabbitmq.jms.admin.RMQConnectionFactory;
import jakarta.jms.ConnectionFactory;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BrokerConfig {
    private final SourceBroker sourceBroker;
    private final TargetBroker targetBroker;

    @Bean
    public ConnectionFactory sourceConnectionFactory() {
        return getConnectionFactory(sourceBroker);
    }

    @Bean
    public ConnectionFactory targetConnectionFactory() {
        return getConnectionFactory(targetBroker);
    }

    private ConnectionFactory getConnectionFactory(BrokerProperties properties) {
        return switch (properties.getType()) {
            case ACTIVE -> getActiveFactory(properties);
            case ARTEMIS -> getArtemisFactory(properties);
            case IBM -> getIbmFactory(properties);
            case RABBIT -> getRabbitFactory(properties);
        };
    }

    private ConnectionFactory getActiveFactory(BrokerProperties properties) {
        var factory = new org.apache.activemq.ActiveMQConnectionFactory(
                properties.getUsername(), properties.getPassword(), properties.getUrl()
        );
        factory.setTrustAllPackages(true);
        return factory;
    }

    private ConnectionFactory getArtemisFactory(BrokerProperties properties) {
        return new org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory(
                properties.getUrl(), properties.getUsername(), properties.getPassword()
        );
    }

    @SneakyThrows
    private ConnectionFactory getRabbitFactory(BrokerProperties properties) {
        var factory = new RMQConnectionFactory();
        factory.setUri(properties.getUrl());
        factory.setUsername(properties.getUsername());
        factory.setPassword(properties.getPassword());
        return factory;
    }

    @SneakyThrows
    private ConnectionFactory getIbmFactory(BrokerProperties properties) {
        var factory = new MQQueueConnectionFactory();
        factory.setQueueManager(properties.getManager());
        factory.setChannel(properties.getChannel());
        factory.setConnectionNameList(properties.getUrl());
        factory.setStringProperty(CommonConstants.USERID, properties.getUsername());
        factory.setStringProperty(CommonConstants.PASSWORD, properties.getPassword());
        factory.setIntProperty(CommonConstants.WMQ_CONNECTION_MODE, CommonConstants.WMQ_CM_CLIENT);
        return factory;
    }
}
