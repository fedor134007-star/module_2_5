package com.module_2_5.example.service;

import com.module_2_5.example.entity.EventEntity;
import com.module_2_5.example.entity.EventStatus;
import com.module_2_5.example.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    @Override
    public Mono<Void> createEvent(Long fileId, Long userId) {
        EventEntity event = EventEntity.builder()
                .fileId(fileId)
                .userId(userId)
                .status(EventStatus.CREATED)
                .timestamp(LocalDateTime.now())
                .build();
        return eventRepository.save(event).onErrorResume(e -> {
            log.error(e.getMessage());
            return Mono.error(e);
        }).then();
    }

    @Override
    public Mono<EventEntity> updateEvent(EventStatus eventStatus, Long fileId) {
        return eventRepository.findByFileId(fileId).flatMap(event -> {
            event.setStatus(eventStatus);
            event.setTimestamp(LocalDateTime.now());
            return eventRepository.save(event);
        }).onErrorResume(e -> {
            log.error(e.getMessage());
            return Mono.error(e);
        });
    }

    @Override
    public Mono<EventEntity> findEventById(Long eventId) {
        return eventRepository.findById(eventId);
    }

    @Override
    public Flux<EventEntity> findEvents() {
        return eventRepository.findAll();
    }
}
