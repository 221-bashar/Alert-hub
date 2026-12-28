package com.mst.alerthub.user.dto;

import com.mst.alerthub.common.model.Permission;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;


public record CreateUserRequest(@NotBlank @Size(max = 50) String Username,
                                @NotBlank @Email String email,
                                @NotBlank @Pattern(regexp = "05\\d{8}$") String phone,
                                @NotBlank @NotBlank String password,
                                boolean isAdmin,
                                List<Permission> permissions) {


}
