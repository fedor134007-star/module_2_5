package com.module_2_5.example.service;

import com.module_2_5.example.entity.EventEntity;
import com.module_2_5.example.entity.EventStatus;
import com.module_2_5.example.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    private EventEntity testEvent;

    @BeforeEach
    void setUp() {
        testEvent = EventEntity.builder()
                .id(1L)
                .fileId(100L)
                .userId(200L)
                .status(EventStatus.CREATED)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Test
    void createEvent_ShouldSaveEvent() {
        when(eventRepository.save(any(EventEntity.class))).thenReturn(Mono.just(testEvent));

        Mono<Void> result = eventService.createEvent(100L, 200L);

        StepVerifier.create(result)
                .verifyComplete();

        verify(eventRepository, times(1)).save(any(EventEntity.class));
        System.out.println("✓ createEvent сохраняет событие!");
    }

    @Test
    void createEvent_ShouldHandleError() {
        when(eventRepository.save(any(EventEntity.class)))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        Mono<Void> result = eventService.createEvent(100L, 200L);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ createEvent обрабатывает ошибки!");
    }

    @Test
    void updateEvent_ShouldUpdateStatus() {
        EventEntity updatedEvent = testEvent.toBuilder()
                .status(EventStatus.UPDATED)
                .build();

        when(eventRepository.findByFileId(100L)).thenReturn(Mono.just(testEvent));
        when(eventRepository.save(any(EventEntity.class))).thenReturn(Mono.just(updatedEvent));

        Mono<EventEntity> result = eventService.updateEvent(EventStatus.UPDATED, 100L);

        StepVerifier.create(result)
                .expectNextMatches(event -> event.getStatus() == EventStatus.UPDATED)
                .verifyComplete();

        verify(eventRepository, times(1)).findByFileId(100L);
        verify(eventRepository, times(1)).save(any(EventEntity.class));
        System.out.println("✓ updateEvent обновляет статус на UPDATED!");
    }

    @Test
    void updateEvent_ShouldSetDeletedStatus() {
        EventEntity deletedEvent = testEvent.toBuilder()
                .status(EventStatus.DELETED)
                .build();

        when(eventRepository.findByFileId(100L)).thenReturn(Mono.just(testEvent));
        when(eventRepository.save(any(EventEntity.class))).thenReturn(Mono.just(deletedEvent));

        Mono<EventEntity> result = eventService.updateEvent(EventStatus.DELETED, 100L);

        StepVerifier.create(result)
                .expectNextMatches(event -> event.getStatus() == EventStatus.DELETED)
                .verifyComplete();

        System.out.println("✓ updateEvent обновляет статус на DELETED!");
    }

    @Test
    void updateEvent_ShouldHandleNotFound() {
        when(eventRepository.findByFileId(100L)).thenReturn(Mono.empty());

        Mono<EventEntity> result = eventService.updateEvent(EventStatus.UPDATED, 100L);

        StepVerifier.create(result)
                .verifyComplete();

        verify(eventRepository, times(1)).findByFileId(100L);
        verify(eventRepository, never()).save(any(EventEntity.class));
        System.out.println("✓ updateEvent не падает если файл не найден!");
    }

    @Test
    void updateEvent_ShouldHandleError() {
        when(eventRepository.findByFileId(100L))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        Mono<EventEntity> result = eventService.updateEvent(EventStatus.UPDATED, 100L);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ updateEvent обрабатывает ошибки!");
    }

    @Test
    void findEventById_ShouldReturnEvent() {
        when(eventRepository.findById(1L)).thenReturn(Mono.just(testEvent));

        Mono<EventEntity> result = eventService.findEventById(1L);

        StepVerifier.create(result)
                .expectNextMatches(event ->
                        event.getId() == 1L &&
                                event.getFileId() == 100L &&
                                event.getUserId() == 200L &&
                                event.getStatus() == EventStatus.CREATED)
                .verifyComplete();

        System.out.println("✓ findEventById возвращает событие!");
    }

    @Test
    void findEventById_ShouldReturnEmpty() {
        when(eventRepository.findById(999L)).thenReturn(Mono.empty());

        Mono<EventEntity> result = eventService.findEventById(999L);

        StepVerifier.create(result)
                .verifyComplete();

        System.out.println("✓ findEventById возвращает пусто если нет события!");
    }

    @Test
    void findEvents_ShouldReturnAllEvents() {
        EventEntity event2 = EventEntity.builder()
                .id(2L)
                .fileId(101L)
                .userId(201L)
                .status(EventStatus.UPDATED)
                .timestamp(LocalDateTime.now())
                .build();

        when(eventRepository.findAll()).thenReturn(Flux.just(testEvent, event2));

        Flux<EventEntity> result = eventService.findEvents();

        StepVerifier.create(result)
                .expectNextCount(2)
                .verifyComplete();

        System.out.println("✓ findEvents возвращает все события!");
    }

    @Test
    void findEvents_ShouldReturnEmpty() {
        when(eventRepository.findAll()).thenReturn(Flux.empty());

        Flux<EventEntity> result = eventService.findEvents();

        StepVerifier.create(result)
                .verifyComplete();

        System.out.println("✓ findEvents возвращает пустой поток если нет событий!");
    }
}