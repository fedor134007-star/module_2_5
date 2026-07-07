package com.module_2_5.example.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class UserEntity {
    @Id
    private Long id;

    @Column("username")
    private String username;

    @Column("password")
    private String password;

    @Column("role")
    private UserRole role;

    @Column("first_name")
    private String firstName;

    @Column("last_name")
    private String lastName;

    @Column("enabled")
    private boolean enabled;


    @ToString.Include(name = "password")
    private String maskPassword() {
        return "********";
    }
}
