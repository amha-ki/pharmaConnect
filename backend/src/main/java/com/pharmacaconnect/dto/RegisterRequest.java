package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank @Size(max = 150) String fullName,
    @NotBlank @Email @Size(max = 255) String email,
    @Size(max = 30) String phone,
    @NotBlank @Size(min = 8, max = 128) String password,
    @NotNull UserRole role,
    @Size(max = 200) String businessName,
    @Size(max = 255) String address,
    @Size(max = 100) String licenseNumber
) {}
