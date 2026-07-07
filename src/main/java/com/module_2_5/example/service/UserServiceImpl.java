package com.module_2_5.example.service;

import com.module_2_5.example.entity.UserEntity;
import com.module_2_5.example.entity.UserRole;
import com.module_2_5.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public Mono<UserEntity> registerUser(UserEntity  userEntity) {
        return userRepository.save(userEntity
                .toBuilder()
                .password(passwordEncoder
                        .encode(userEntity.getPassword()))
                        .role(UserRole.USER)
                        .enabled(true)
                .build()).doOnSuccess(entity -> {
                    log.info("User register success", entity);
        });
    }

    public Mono<UserEntity> getUserById( Long id) {
        return userRepository.findById(id);
    }

    public Mono<UserEntity> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
