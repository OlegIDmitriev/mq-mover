package com.dmitriev.i.oleg.mq.mover.util;

import jakarta.jms.*;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.Enumeration;

@Slf4j
@RequiredArgsConstructor
public class MessageCloner {
    private final Session targetSession;
    private final HeaderMapper headerMapper = new HeaderMapper();

    @SneakyThrows
    public Message clone(Message from) {
        log.debug("Convert message {} with type {}", from.getJMSMessageID(), from.getClass().getName());
        Message to =switch (from) {
            case TextMessage m -> targetSession.createTextMessage(m.getText());
            case ObjectMessage m -> targetSession.createObjectMessage(m.getObject());
            case BytesMessage m -> clone(m);
            case MapMessage m -> clone(m);
            case StreamMessage m -> clone(m);
            default -> throw new IllegalArgumentException("Unknown message type: " + from.getClass().getName());
        };

        return to;
    }

    @SneakyThrows
    private Message clone(BytesMessage from) {
        var bytes = new byte[(int) from.getBodyLength()];
        from.reset();
        from.readBytes(bytes);

        var to = targetSession.createBytesMessage();
        to.writeBytes(bytes);
        return to;
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private Message clone(MapMessage from) {
        var to = targetSession.createMapMessage();
        var mapNames = (Enumeration<String>) from.getMapNames();
        while (mapNames.hasMoreElements()) {
            var propertyName = mapNames.nextElement();
            var propertyValue = from.getObject(propertyName);
            to.setObject(propertyName, propertyValue);
        }

        return to;
    }

    @SneakyThrows
    private Message clone(StreamMessage from) {
        from.reset();
        var body = from.readObject();
        var to = targetSession.createStreamMessage();
        to.writeObject(body);

        return to;
    }


}
