package com.mst.alerthub.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Setter
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Setter
    @Column(name = "phone", nullable = false, length = 16)
    private String phone;

    @Setter
    @Column(name = "password", nullable = false, length = 255)
    private String passwordHash;

    @Setter
    @Column(name = "is_admin", nullable = false)
    private boolean isAdmin = false;
}
