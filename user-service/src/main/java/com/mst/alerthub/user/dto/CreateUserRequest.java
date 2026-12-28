package com.mst.alerthub.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateUserRequest(@NotBlank @Size(min = 3, max = 50) String username, @NotBlank @Email String email,
                                @NotBlank @Pattern(regexp = "05\\d{8}$") String phone,
                                @NotBlank @Size(min = 8) String password, List<String> permissions) {










}



