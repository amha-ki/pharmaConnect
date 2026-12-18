package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.ListingStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateListingRequest(
    @NotBlank @Size(max = 150) String genericName,
    @Size(max = 150) String brandName,
    @Size(max = 50) String strength,
    @Size(max = 50) String dosageForm,
    @Size(max = 150) String manufacturer,
    @NotNull @Positive BigDecimal quantity,
    @NotBlank @Size(max = 30) String unit,
    @NotNull @PositiveOrZero BigDecimal price,
    @NotBlank @Pattern(regexp = "[A-Za-z]{3}", message = "Currency must be a three-letter code") String currency,
    @NotNull @Future LocalDate expiryDate,
    @Size(max = 2000) String description,
    @NotNull ListingStatus status
) {}
