package com.ecommerce.notification.service;

import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {
  public void sendOrderCreated(String orderId, String email, BigDecimal total) {
    // TODO: integrate provider (SMTP/SES/etc.)

    log.info("[email] OrderCreated -> {} ({}) total={}", orderId, email, total);
  }
}
