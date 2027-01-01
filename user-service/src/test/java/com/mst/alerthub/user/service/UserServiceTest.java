package com.mst.alerthub.user.service;

import com.mst.alerthub.user.dto.CreateUserRequest;
import com.mst.alerthub.user.entity.User;
import com.mst.alerthub.user.exception.BadRequestException;
import com.mst.alerthub.user.exception.ConflictException;
import com.mst.alerthub.user.exception.NotFoundException;
import com.mst.alerthub.user.repository.RoleRepository;
import com.mst.alerthub.user.repository.UserRepository;
import com.mst.alerthub.user.repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;



@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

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

    @Test
    void deleteUser_admin_throwsBadRequest() {
        // arrange: an admin user, and the mock returns it for id 1
        User admin = new User();
        admin.setAdmin(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        // act + assert: deleteUser(1L) throws BadRequestException
        assertThrows(BadRequestException.class, () -> userService.deleteUser(1L));

        // verify: delete was never called
        verify(userRoleRepository, never()).deleteByUser(any());
        verify(userRepository, never()).delete(any());
    }
    @Test
    void getUser_unknownId_throwsNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.getUser(999L));
    }

    @Test
    void revokePermission_read_throwsBadRequest() {
        User user = new User();
        user.setAdmin(false);
        when(userRepository.findById(1002L)).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> userService.revokePermission(1002L, "read"));

        verify(userRoleRepository, never()).deleteByUserAndRole(any(), any());
    }

    @Test
    void createUser_duplicateUsername_throwsConflict() {
        CreateUserRequest request = new CreateUserRequest(
            "alice", "alice@example.com", "0512345678", "password123", List.of("read")
        );
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.createUser(request));

        verify(userRepository, never()).save(any());
    }

}
