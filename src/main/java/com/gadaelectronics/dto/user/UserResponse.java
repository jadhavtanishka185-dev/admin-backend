package com.gadaelectronics.dto.user;

import com.gadaelectronics.entity.Role;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String phone,
        Integer age,
        Role role
) {}

