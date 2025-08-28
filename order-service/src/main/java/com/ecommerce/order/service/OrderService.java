package com.ecommerce.order.service;

import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OutboxEvent;
import com.ecommerce.order.model.OrderCreateRequest;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.OutboxRepository;
import com.ecommerce.order.util.MaskingUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderRepository orders;
  private final OutboxRepository outbox;
  private final ObjectMapper mapper;

  @Transactional
  public String create(OrderCreateRequest request) {
    log.info("Creating order for customer: {}", MaskingUtil.maskEmail(request.customerEmail()));

    Order order = Order.builder()
        .customerEmail(request.customerEmail())
        .totalAmount(request.totalAmount())
        .build();

    Order savedOrder = orders.save(order);

    OutboxEvent event = OutboxEvent.builder()
        .aggregatetype("orders")
        .aggregateid(savedOrder.getId().toString())
        .type("OrderCreated")
        .payload(getPayloadAsJson(savedOrder))
        .build();

    outbox.save(event);
    log.info("Saved order: {}", savedOrder.getId());

    return savedOrder.getId().toString();
  }

  private String getPayloadAsJson(Order order) {
    try {
      return mapper.writeValueAsString(order);
    } catch (Exception e) {
      throw new RuntimeException("Failed to serialize payload", e);
    }
  }

}
