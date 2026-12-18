package com.pharmacaconnect.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminUserStatusRequest(
    @NotNull Boolean blocked,
    @Size(max = 2000) String reason
) {}
