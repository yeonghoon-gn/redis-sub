package com.redis.event.redissub;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class EventStreamListener implements StreamListener<String, ObjectRecord<String, String>> {

    private final ObjectMapper objectMapper;
    private final EventRepository eventRepository;

    @Override
    public void onMessage(ObjectRecord<String, String> message) {
        try {
            EventSpec eventSpec = extractEventSpec(message);

            eventRepository.save(new Event(eventSpec.name(), eventSpec.seq()));
            log.info("Event saved: {}", eventSpec);
        } catch (Exception e) {
            log.error("Error while processing message: {}", message, e);
        }
    }

    private EventSpec extractEventSpec(ObjectRecord<String, String> message) {
        try {
            return objectMapper.readValue(message.getValue(), EventSpec.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
