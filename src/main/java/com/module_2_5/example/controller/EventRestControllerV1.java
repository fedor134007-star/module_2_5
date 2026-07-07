package com.module_2_5.example.controller;

import com.module_2_5.example.entity.EventEntity;
import com.module_2_5.example.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/v1/events")
public class EventRestControllerV1 {
    private final EventService eventService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MODERATOR')")
    public Mono<EventEntity> getEventById(@PathVariable("id") Long id) {
       return eventService.findEventById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Flux<EventEntity> getAllEvents() {
        return eventService.findEvents();
    }
}
