package com.pharmacaconnect.dto;

import com.pharmacaconnect.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {}
