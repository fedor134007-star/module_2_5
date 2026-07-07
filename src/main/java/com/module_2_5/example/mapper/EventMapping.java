package com.module_2_5.example.mapper;

import com.module_2_5.example.dto.EventDto;
import com.module_2_5.example.entity.EventEntity;
import com.module_2_5.example.entity.EventStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapping {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "file", ignore = true)
    EventDto toDto(EventEntity entity);

    @Mapping(target = "id", ignore = true)
    EventEntity toEntity(EventDto dto);

    default String statusToString(EventStatus status) {
        return status != null ? status.name() : null;
    }

    default EventStatus stringToStatus(String status) {
        return status != null ? EventStatus.valueOf(status) : null;
    }
}