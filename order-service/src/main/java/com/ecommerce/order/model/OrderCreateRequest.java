// OrderCreateRequest.java

package com.ecommerce.order.model;
import java.math.BigDecimal;

public record OrderCreateRequest(String customerEmail, BigDecimal totalAmount) { }
