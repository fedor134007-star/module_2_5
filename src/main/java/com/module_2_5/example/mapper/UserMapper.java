package com.module_2_5.example.mapper;

import com.module_2_5.example.dto.UserDto;
import com.module_2_5.example.entity.UserEntity;
import com.module_2_5.example.entity.UserRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto map(UserEntity userEntity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", source = "role")
    @Mapping(target = "enabled", constant = "true")
    UserEntity map(UserDto dto);

    default String mapRoleToString(UserRole role) {
        return role != null ? role.name() : null;
    }

    default UserRole mapStringToRole(String role) {
        return role != null ? UserRole.valueOf(role) : null;
    }
}
