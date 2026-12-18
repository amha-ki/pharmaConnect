package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.VerificationStatus;
import java.time.Instant;

public record PendingWholesalerResponse(
    Long id,
    String companyName,
    String address,
    String licenseNumber,
    String fullName,
    String email,
    String phone,
    Instant submittedAt,
    VerificationStatus verificationStatus
) {}
