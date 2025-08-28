package com.ecommerce.notification.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedMessage {
  @Id
  private String id;
  private String topic;
  private int partition;
  private long offsett;
  private OffsetDateTime processedAt;

}
