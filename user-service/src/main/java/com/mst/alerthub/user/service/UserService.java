package com.mst.alerthub.user.service;

import com.mst.alerthub.common.model.Permission;
import com.mst.alerthub.user.dto.CreateUserRequest;
import com.mst.alerthub.user.dto.UserResponse;
import com.mst.alerthub.user.entity.Role;
import com.mst.alerthub.user.entity.User;
import com.mst.alerthub.user.entity.UserRole;
import com.mst.alerthub.user.exception.BadRequestException;
import com.mst.alerthub.user.exception.ConflictException;
import com.mst.alerthub.user.repository.RoleRepository;
import com.mst.alerthub.user.repository.UserRepository;
import com.mst.alerthub.user.repository.UserRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
        UserRepository userRepository,
        RoleRepository roleRepository,
        UserRoleRepository userRoleRepository,
        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already exists: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already exists: " + request.email());
        }

        // 3. Check permission strings are valid -> if not, throw 400
        List<Permission> permissions = toPermissions(request.permissions());

        // 4. Build User entity, hash password, set admin = false, save it
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAdmin(false);
        User saved = userRepository.save(user);

        // 5. Save a UserRole row for each permission
        for (Permission permission : permissions) {
            Role role = roleRepository.findByRole(permission)
                .orElseThrow(() -> new IllegalStateException("Role not found: " + permission));
            UserRole userRole = new UserRole();
            userRole.setUser(saved);
            userRole.setRole(role);
            userRoleRepository.save(userRole);
        }

        // 6. Convert saved User to UserResponse and return it
        return new UserResponse(
            saved.getId(),
            saved.getUsername(),
            saved.getEmail(),
            saved.getPhone(),
            saved.isAdmin(),
            permissions
        );
    }

    private List<Permission> toPermissions(List<String> names) {
        List<Permission> result = new ArrayList<>();

        if (names != null) {
            for (String name : names) {
                Permission permission;
                try {
                    permission = Permission.valueOf(name);
                } catch (IllegalArgumentException e) {
                    throw new BadRequestException("unknown permission: " + name);
                }

                if (!result.contains(permission)) {
                    result.add(permission);
                }
            }
        }

        if (!result.contains(Permission.read)) {
            result.add(Permission.read);
        }

        return result;
    }
}
