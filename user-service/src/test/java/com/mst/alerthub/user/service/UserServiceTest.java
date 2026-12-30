package com.mst.alerthub.user.service;

import com.mst.alerthub.user.dto.CreateUserRequest;
import com.mst.alerthub.user.exception.BadRequestException;
import com.mst.alerthub.user.repository.RoleRepository;
import com.mst.alerthub.user.repository.UserRepository;
import com.mst.alerthub.user.repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private UserService userService;

    @Test
    void createUser_unknownPermission_throwsBadRequest() {
        CreateUserRequest request = new CreateUserRequest(
            "alice", "alice@example.com", "0512345678", "password123", List.of("createActon")
        );

        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);

        BadRequestException ex = assertThrows(
            BadRequestException.class,
            () -> userService.createUser(request)
        );
        assertEquals("unknown permission: createActon", ex.getMessage());
    }
}
