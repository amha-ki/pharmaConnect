package com.pharmacaconnect.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateOrderRequest(
    @NotNull Long listingId,
    @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal quantity,
    @Size(max = 2000) String notes
) {}
