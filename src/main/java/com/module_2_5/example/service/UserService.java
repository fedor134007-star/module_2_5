package com.module_2_5.example.service;

import com.module_2_5.example.entity.UserEntity;
import reactor.core.publisher.Mono;

public interface UserService {

    Mono<UserEntity> registerUser(UserEntity userEntity);

    Mono<UserEntity> getUserById(Long id);

    Mono<UserEntity> getUserByUsername(String username);
}
