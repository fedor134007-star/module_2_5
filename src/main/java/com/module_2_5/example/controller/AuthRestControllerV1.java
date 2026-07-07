package com.module_2_5.example.controller;

import com.module_2_5.example.dto.AuthResponseDto;
import com.module_2_5.example.dto.AuthRequestDto;
import com.module_2_5.example.dto.UserDto;
import com.module_2_5.example.entity.UserEntity;
import com.module_2_5.example.mapper.UserMapper;
import com.module_2_5.example.security.CustomPrincipal;
import com.module_2_5.example.security.SecurityService;
import com.module_2_5.example.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthRestControllerV1 {
    private final SecurityService securityService;
    private final UserService userService;
    private final UserMapper userMapper;


    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Mono<UserDto> register(@RequestBody UserDto dto) {
        UserEntity entity = userMapper.map(dto);
        return userService.registerUser(entity)
                .map(userMapper::map);
    }

    @PostMapping("/login")
    public Mono<AuthResponseDto> login(@RequestBody AuthRequestDto dto) {
        return securityService.authenticate(dto.getUsername(), dto.getPassword())
                .flatMap(tokenDetails -> Mono.just(
                        AuthResponseDto.builder()
                                .userId(tokenDetails.getUserId())
                                .token(tokenDetails.getToken())
                                .issuedAt(tokenDetails.getIssuedAt())
                                .expiredAt(tokenDetails.getExpiredAt())
                                .build()
                ));
    }

    @GetMapping("/info")
    public Mono<UserDto> getUserInfo(Authentication authentication) {
        CustomPrincipal customPrincipal = (CustomPrincipal) authentication.getPrincipal();

        assert customPrincipal != null;
        return userService.getUserById(customPrincipal.getId())
                .map(userMapper::map);
    }
}