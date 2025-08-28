package com.ecommerce.notification.repository;

import com.ecommerce.notification.entity.ProcessedMessage;
import org.springframework.data.repository.CrudRepository;

public interface ProcessedMessageRepository extends CrudRepository<ProcessedMessage, String> {
}
