package com.module_2_5.example.service;

import com.module_2_5.example.entity.EventEntity;
import com.module_2_5.example.entity.EventStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventService {
    Mono<Void> createEvent(Long fileId, Long userId);

    Mono<EventEntity> updateEvent(EventStatus eventStatus, Long eventId);

    Mono<EventEntity> findEventById(Long eventId);

    Flux<EventEntity> findEvents();



}
