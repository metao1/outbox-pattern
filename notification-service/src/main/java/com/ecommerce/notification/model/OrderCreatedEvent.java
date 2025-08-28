package com.ecommerce.notification.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderCreatedEvent(
    String orderId,
    String customerEmail,
    BigDecimal totalAmount,
    String status,
    String createdAt
) {
}
