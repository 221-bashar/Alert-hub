package com.mst.alerthub.user.controller;

import com.mst.alerthub.user.dto.CreateUserRequest;
import com.mst.alerthub.user.dto.UserResponse;
import com.mst.alerthub.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAllUsers();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @PostMapping("/{id}/permissions/{permission}")
    public UserResponse grant(
        @PathVariable Long id,
        @PathVariable String permission) {
        return userService.grantPermission(id, permission);
    }

    @DeleteMapping("/{id}/permissions/{permission}")
    public UserResponse revoke(
        @PathVariable Long id,
        @PathVariable String permission) {
        return userService.revokePermission(id, permission);
    }
}
