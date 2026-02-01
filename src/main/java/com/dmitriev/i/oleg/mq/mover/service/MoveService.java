package com.dmitriev.i.oleg.mq.mover.service;

import com.dmitriev.i.oleg.mq.mover.config.properties.Options;
import com.dmitriev.i.oleg.mq.mover.config.properties.Queues;
import com.dmitriev.i.oleg.mq.mover.config.properties.SourceBroker;
import com.dmitriev.i.oleg.mq.mover.config.properties.TargetBroker;
import com.dmitriev.i.oleg.mq.mover.util.MessageCloner;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.Session;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MoveService {
    private final ConnectionFactory sourceConnectionFactory;
    private final ConnectionFactory targetConnectionFactory;
    private final SourceBroker sourceBroker;
    private final TargetBroker targetBroker;
    private final Queues queues;
    private final Options options;

    private MessageCloner messageCloner;
    private Message lastReceivedMessage;

    @SneakyThrows
    public void move() {
        log.info("Source broker {} {}", sourceBroker.getType(), sourceBroker.getUrl());
        log.info("Target broker {} {}", targetBroker.getType(), targetBroker.getUrl());
        log.info("Total queue list size {}", queues.getQueues().size());

        Session sourceSession = null;
        Session targetSession = null;

        try (
                var sourceConnection = sourceConnectionFactory.createConnection();
                var targetConnection = targetConnectionFactory.createConnection();
        ) {
            sourceSession = sourceConnection.createSession(true, Session.SESSION_TRANSACTED);
            targetSession = targetConnection.createSession(true, Session.SESSION_TRANSACTED);
            sourceConnection.start();
            targetConnection.start();
            messageCloner = new MessageCloner(targetSession);

            for (var queuePair : queues.getQueues()) {
                move(sourceSession, queuePair.getSource(), targetSession, queuePair.getTarget());
            }
        } catch (Exception e) {
            if (lastReceivedMessage != null) {
                log.warn("Last received message {}", lastReceivedMessage.getJMSMessageID());
            }
            log.error("Move message exception", e);
            rollback(sourceSession);
            rollback(targetSession);
        }
    }

    private void move(Session sourceSession, String sourceQueue, Session targetSession, String targetQueue) throws JMSException {
        log.info("Moving messages from {} to {}", sourceQueue, targetQueue);
        var consumer = sourceSession.createConsumer(sourceSession.createQueue(sourceQueue));
        var producer = targetSession.createProducer(targetSession.createQueue(targetQueue));
        var count = 0L;
        Message message;

        while ((message = consumer.receive(options.getReceiveTimeoutMs())) != null) {
            log.debug("Move message {}", message.getJMSMessageID());
            lastReceivedMessage = message;
            var targetMessage = cloneIfNeeded(message);
            producer.send(targetMessage);
            count++;

            if (count % options.getCommitBatchSize() == 0) {
                // commit regular full size batch
                log.info("Commit messages. Last message number {}", count);
                commit(sourceSession, targetSession);
            }
        }

        if (count % options.getCommitBatchSize() != 0) {
            // commit last partial size batch
            log.info("Commit messages. Last message number {}", count);
            commit(sourceSession, targetSession);
        }

        log.info("Moved {} messages from {} to {}", count, sourceQueue, targetQueue);
        lastReceivedMessage = null;
    }

    private void commit(Session sourceSession, Session targetSession) throws JMSException {
        targetSession.commit();
        sourceSession.commit();
    }

    private Message cloneIfNeeded(Message from) {
        if (options.isCloneMessageForTargetBroker()) {
            return messageCloner.clone(from);
        }

        return from;
    }

    private void rollback(Session session) {
        try {
            if (session != null) session.rollback();
        } catch (JMSException e) {
            log.error("Rollback session exception", e);
        }
    }
}
