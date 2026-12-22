package com.shopflow.order.messaging;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

/** Écrit un événement dans l'outbox. DOIT être appelé dans la transaction métier existante. */
@Component
public class OutboxWriter {

    private final OutboxRepository outbox;
    private final JsonMapper jsonMapper;

    public OutboxWriter(OutboxRepository outbox, JsonMapper jsonMapper) {
        this.outbox = outbox;
        this.jsonMapper = jsonMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)   // échoue si appelé hors transaction
    public void write(String topic, String key, UUID eventId, Object event) {
        outbox.save(new OutboxEvent(eventId, topic, key, event.getClass().getName(),
                jsonMapper.writeValueAsString(event)));
    }
}
