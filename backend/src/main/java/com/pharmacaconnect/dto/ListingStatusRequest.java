package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.ListingStatus;
import jakarta.validation.constraints.NotNull;

public record ListingStatusRequest(
    @NotNull ListingStatus status
) {}
