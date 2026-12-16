package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.ListingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ListingResponse(
    Long id,
    Long wholesalerId,
    String companyName,
    String genericName,
    String brandName,
    String strength,
    String dosageForm,
    String manufacturer,
    BigDecimal quantity,
    String unit,
    BigDecimal price,
    String currency,
    LocalDate expiryDate,
    String description,
    ListingStatus status,
    Instant updatedAt
) {}
