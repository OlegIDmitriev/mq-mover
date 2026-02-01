package com.dmitriev.i.oleg.mq.mover.util;

import jakarta.jms.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.Enumeration;

@Slf4j
public class HeaderMapper {

    @SneakyThrows
    @SuppressWarnings("unchecked")
    public void copyHeaders(Message from, Message to, Session targetSession) {
        log.debug("Copy headers from {}", from.getJMSMessageID());

        var propertyNames = (Enumeration<String>) from.getPropertyNames();
        while (propertyNames.hasMoreElements()) {
            var propertyName = propertyNames.nextElement();
            var propertyValue = from.getObjectProperty(propertyName);
            to.setObjectProperty(propertyName, propertyValue);
        }

        to.setJMSCorrelationID(from.getJMSCorrelationID());
        to.setJMSReplyTo(convert(from.getJMSReplyTo(), targetSession));
        to.setJMSRedelivered(from.getJMSRedelivered());
        to.setJMSType(from.getJMSType());
        to.setJMSTimestamp(from.getJMSTimestamp());
        to.setJMSPriority(from.getJMSPriority());
        to.setJMSDeliveryMode(from.getJMSDeliveryMode());
        to.setJMSExpiration(from.getJMSExpiration());
    }

    @SneakyThrows
    private Destination convert(Destination fromDestination, Session targetSession) {
        if (fromDestination == null) return null;

        return switch (fromDestination) {
            case Queue queue -> targetSession.createQueue(queue.getQueueName());
            case Topic topic -> targetSession.createTopic(topic.getTopicName());
            default -> null;
        };
    }
}
