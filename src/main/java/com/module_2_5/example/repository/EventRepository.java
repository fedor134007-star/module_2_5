package com.module_2_5.example.repository;

import com.module_2_5.example.entity.EventEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface EventRepository extends R2dbcRepository<EventEntity, Long> {
    Mono<EventEntity> findByFileId(Long fileId);
}
