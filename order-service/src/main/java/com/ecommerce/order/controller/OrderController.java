package com.ecommerce.order.controller;

import com.ecommerce.order.model.OrderCreateRequest;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {
  private final OrderService service;

  @PostMapping
  public String create(@RequestBody OrderCreateRequest request) {
    return service.create(request);
  }

}
