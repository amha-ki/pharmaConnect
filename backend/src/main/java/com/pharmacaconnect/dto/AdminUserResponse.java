package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.UserRole;
import java.time.Instant;

public record AdminUserResponse(
    Long id,
    String fullName,
    String email,
    String phone,
    UserRole role,
    AccountStatus status,
    Instant createdAt
) {}
