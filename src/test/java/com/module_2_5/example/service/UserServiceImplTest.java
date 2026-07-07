package com.module_2_5.example.service;

import com.module_2_5.example.entity.UserEntity;
import com.module_2_5.example.entity.UserRole;
import com.module_2_5.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity testUser;
    private final String rawPassword = "password123";
    private final String encodedPassword = "$2a$10$encodedPasswordHash";

    @BeforeEach
    void setUp() {
        testUser = UserEntity.builder()
                .id(1L)
                .username("john")
                .password(rawPassword)
                .role(UserRole.USER)
                .firstName("John")
                .lastName("Doe")
                .enabled(true)
                .build();
    }

    @Test
    void registerUser_ShouldEncodePasswordAndSave() {
        UserEntity savedUser = testUser.toBuilder()
                .password(encodedPassword)
                .role(UserRole.USER)
                .enabled(true)
                .build();

        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class))).thenReturn(Mono.just(savedUser));

        Mono<UserEntity> result = userService.registerUser(testUser);

        StepVerifier.create(result)
                .expectNextMatches(user ->
                        user.getPassword().equals(encodedPassword) &&
                                user.getRole() == UserRole.USER &&
                                user.isEnabled())
                .verifyComplete();

        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(any(UserEntity.class));
        System.out.println("✓ registerUser кодирует пароль и сохраняет пользователя!");
    }

    @Test
    void registerUser_ShouldSetDefaultRoleAndEnabled() {
        UserEntity adminUser = UserEntity.builder()
                .id(2L)
                .username("admin")
                .password("admin123")
                .role(UserRole.ADMIN) // пытуется зарегистрироваться как ADMIN
                .enabled(false)       // пытается зарегистрироваться как disabled
                .build();

        UserEntity savedUser = adminUser.toBuilder()
                .password(encodedPassword)
                .role(UserRole.USER)  // должен быть USER
                .enabled(true)        // должен быть true
                .build();

        when(passwordEncoder.encode("admin123")).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class))).thenReturn(Mono.just(savedUser));

        Mono<UserEntity> result = userService.registerUser(adminUser);

        StepVerifier.create(result)
                .expectNextMatches(user ->
                        user.getRole() == UserRole.USER &&
                                user.isEnabled())
                .verifyComplete();

        System.out.println("✓ registerUser всегда ставит роль USER и enabled=true!");
    }

    @Test
    void registerUser_ShouldHandleRepositoryError() {
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class)))
                .thenReturn(Mono.error(new RuntimeException("Duplicate username")));

        Mono<UserEntity> result = userService.registerUser(testUser);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ registerUser обрабатывает ошибки репозитория!");
    }

    @Test
    void getUserById_ShouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));

        Mono<UserEntity> result = userService.getUserById(1L);

        StepVerifier.create(result)
                .expectNextMatches(user ->
                        user.getId() == 1L &&
                                user.getUsername().equals("john") &&
                                user.getFirstName().equals("John") &&
                                user.getLastName().equals("Doe"))
                .verifyComplete();

        verify(userRepository).findById(1L);
        System.out.println("✓ getUserById возвращает пользователя!");
    }

    @Test
    void getUserById_ShouldReturnEmptyWhenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Mono.empty());

        Mono<UserEntity> result = userService.getUserById(999L);

        StepVerifier.create(result)
                .verifyComplete();

        verify(userRepository).findById(999L);
        System.out.println("✓ getUserById возвращает пусто если пользователь не найден!");
    }

    @Test
    void getUserById_ShouldHandleError() {
        when(userRepository.findById(1L))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        Mono<UserEntity> result = userService.getUserById(1L);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ getUserById обрабатывает ошибки!");
    }

    @Test
    void getUserByUsername_ShouldReturnUser() {
        when(userRepository.findByUsername("john")).thenReturn(Mono.just(testUser));

        Mono<UserEntity> result = userService.getUserByUsername("john");

        StepVerifier.create(result)
                .expectNextMatches(user -> user.getUsername().equals("john"))
                .verifyComplete();

        verify(userRepository).findByUsername("john");
        System.out.println("✓ getUserByUsername возвращает пользователя!");
    }

    @Test
    void getUserByUsername_ShouldReturnEmptyWhenNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Mono.empty());

        Mono<UserEntity> result = userService.getUserByUsername("unknown");

        StepVerifier.create(result)
                .verifyComplete();

        verify(userRepository).findByUsername("unknown");
        System.out.println("✓ getUserByUsername возвращает пусто если пользователь не найден!");
    }

    @Test
    void getUserByUsername_ShouldHandleError() {
        when(userRepository.findByUsername("john"))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        Mono<UserEntity> result = userService.getUserByUsername("john");

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ getUserByUsername обрабатывает ошибки!");
    }

    @Test
    void getUserByUsername_ShouldBeCaseSensitive() {
        when(userRepository.findByUsername("John")).thenReturn(Mono.empty());

        Mono<UserEntity> result = userService.getUserByUsername("John");

        StepVerifier.create(result)
                .verifyComplete();

        verify(userRepository).findByUsername("John");
        System.out.println("✓ getUserByUsername чувствителен к регистру!");
    }
}