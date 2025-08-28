package com.ecommerce.notification.listener;

import com.ecommerce.notification.entity.ProcessedMessage;
import com.ecommerce.notification.model.OrderCreatedEvent;
import com.ecommerce.notification.repository.ProcessedMessageRepository;
import com.ecommerce.notification.service.EmailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventsListener {

  private final EmailService emailService;
  private final ProcessedMessageRepository processedRepo;
  private final ObjectMapper mapper;

  @KafkaListener(
      topics = "outbox.event.orders",
      containerFactory = "ordersKafkaListenerContainerFactory"
  )
  public void onMessage(ConsumerRecord<String, String> record, Acknowledgment ack) throws Exception {
    String topic = record.topic();
    int partition = record.partition();
    long offset = record.offset();
    String key = record.key();
    String outboxId = headerAsString(record.headers(), "id");

    if (outboxId == null || outboxId.isBlank()) {
      log.warn("Missing outbox id header; topic={} partition={} offset={} key={}", topic, partition, offset, key);
    } else if (processedRepo.existsById(outboxId)) {
      log.debug("Duplicate outbox id {}, skipping; topic={} partition={} offset={}", outboxId, topic, partition,
          offset);
      ack.acknowledge();
      return;
    }

    try {
      OrderCreatedEvent event = mapper.readValue(record.value(), OrderCreatedEvent.class);

      emailService.sendOrderCreated(event.orderId(), event.customerEmail(), event.totalAmount());

      if (outboxId != null) {
        processedRepo.save(new ProcessedMessage(outboxId, topic, partition, offset, OffsetDateTime.now()));
      }

      log.info("Processed OrderCreated: orderId={} email={} key={} outboxId={} topic={} p={} o={}",
          event.orderId(), event.customerEmail(), key, outboxId, topic, partition, offset);

      ack.acknowledge();
    } catch (Exception ex) {
      log.error("Failed to process record; topic={} partition={} offset={} key={} outboxId={}", topic, partition,
          offset, key, outboxId, ex);
      throw ex;
    }
  }

  private static String headerAsString(Headers headers, String name) {
    Header h = headers != null ? headers.lastHeader(name) : null;
    return h == null ? null : new String(h.value(), StandardCharsets.UTF_8);
  }

}
