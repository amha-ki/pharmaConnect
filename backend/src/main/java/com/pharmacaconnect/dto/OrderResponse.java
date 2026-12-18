package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
    Long id,
    Long listingId,
    String genericName,
    String brandName,
    String strength,
    BigDecimal quantity,
    String unit,
    BigDecimal unitPrice,
    String currency,
    OrderStatus status,
    String pharmacyName,
    String pharmacyContactName,
    String pharmacyEmail,
    String pharmacyPhone,
    String wholesalerName,
    String wholesalerEmail,
    String wholesalerPhone,
    String notes,
    Instant createdAt,
    Instant updatedAt
) {}
