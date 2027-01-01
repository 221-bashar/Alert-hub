package com.mst.alerthub.user.dto;

import com.mst.alerthub.common.model.Permission;

import java.util.List;

public record UserResponse(
    Long id,
    String username,
    String email,
    String phone,
    boolean isAdmin,
    List<Permission> permissions
) {
}
