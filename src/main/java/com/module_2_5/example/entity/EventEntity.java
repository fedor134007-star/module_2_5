package com.module_2_5.example.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;


@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "events")
public class EventEntity {
    @Id
    private Long id;
    @Column ("user_id")
    private Long userId;
    @Column ("file_id")
    private Long fileId;
    @Column ("status")
    private EventStatus status;
    @Column ("timestamp")
    private LocalDateTime timestamp;
}
