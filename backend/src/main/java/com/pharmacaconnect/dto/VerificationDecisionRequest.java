package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VerificationDecisionRequest(
    @NotNull VerificationStatus status,
    @Size(max = 2000) String notes
) {}
