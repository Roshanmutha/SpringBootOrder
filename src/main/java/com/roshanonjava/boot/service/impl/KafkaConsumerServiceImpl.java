package com.roshanonjava.boot.service.impl;


import com.roshanonjava.boot.dto.OrderDto;
import com.roshanonjava.boot.dto.OrderEvent;
import com.roshanonjava.boot.entity.Order;
import com.roshanonjava.boot.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

@Service
public class KafkaConsumerServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerServiceImpl.class);

    private static final String PAYMENT_FAILED = "PAYMENT_FAILED";
    private static final String INVENTORY_RESERVED = "INVENTORY_RESERVED";
    private static final Object PAYMENT_REFUNDED =  "PAYMENT_REFUNDED";
    private static final String INVENTORY_FAILED = "INVENTORY_FAILED";

    @Autowired
    public KafkaProducerServiceImpl kafkaProducerServiceImpl;

    @Autowired
    public ObjectMapper objectMapper;

    @Autowired
    public OrderRepository repo;

    @KafkaListener(topics = "payment-events", groupId = "orderGroup")
    public void consumePaymentEvents(String message) {
        log.warn("payment-events Message received: {}", message);
        OrderDto orderDto = objectMapper.readValue(message, OrderDto.class);
        String eventFromMessage = orderDto.getOrderStatus(); // Extract event type from the message as needed
        if(PAYMENT_FAILED.equals(eventFromMessage)){
            // Process the PAYMENT_FAILED event
            log.warn("Mark order Cancelled due to PAYMENT_FAILED: {}", message);
            Optional<Order> optional = Optional.of(repo.findById(orderDto.getId()).orElseThrow(() -> new EntityNotFoundException("Entity not found")));
            Order order = optional.get();
            order.setOrderStatus(OrderEvent.ORDER_CANCELLED.name());
            repo.save(order);
            log.warn("@@@@@@@@@@@@@@ORDER CANCELLED !!!!!!!: " + message);
            orderDto.setOrderStatus(OrderEvent.ORDER_CANCELLED.name());
            String jsonString = objectMapper.writeValueAsString(orderDto);
            kafkaProducerServiceImpl.sendMessage(jsonString);
        } else if(PAYMENT_REFUNDED.equals(eventFromMessage)){
            // Process the PAYMENT_FAILED event
            log.warn("Mark order Cancelled due to PAYMENT_REFUNDED: " + message);
            Optional<Order> optional = Optional.of(repo.findById(orderDto.getId()).orElseThrow(() -> new EntityNotFoundException("Entity not found")));
            Order order = optional.get();
            order.setOrderStatus(OrderEvent.ORDER_CANCELLED.name());
            repo.save(order);
            log.warn("@@@@@@@@@@@@@@ORDER CANCELLED !!!!!!!: " + message);
            orderDto.setOrderStatus(OrderEvent.ORDER_CANCELLED.name());
            String jsonString = objectMapper.writeValueAsString(orderDto);
            kafkaProducerServiceImpl.sendMessage(jsonString);
        }
    }

    @KafkaListener(topics = "inventory-events", groupId = "orderGroup")
    public void consumeInventoryEvents(String message) {
        log.warn("inventory-events Message received: {}", message);
        OrderDto orderDto = objectMapper.readValue(message, OrderDto.class);
        String eventFromMessage = orderDto.getOrderStatus(); // Extract event type from the message as needed
        if(INVENTORY_RESERVED.equals(eventFromMessage)){
            log.warn("Update order completed due to INVENTORY_RESERVED: {}", message);
            Optional<Order> optional = Optional.of(repo.findById(orderDto.getId()).orElseThrow(() -> new EntityNotFoundException("Entity not found")));
            Order order = optional.get();
            order.setOrderStatus(OrderEvent.ORDER_COMPLETED.name());
            repo.save(order);
            orderDto.setOrderStatus(OrderEvent.ORDER_COMPLETED.name());
            String jsonString = objectMapper.writeValueAsString(orderDto);
            log.warn("@@@@@@@@@@@@@@ORDER Completed: {}", jsonString);
            kafkaProducerServiceImpl.sendMessage(jsonString);
        }else if (INVENTORY_FAILED.equals(message)){
            log.warn("LET PAYMENT GET REFUNDED ! : {}", message);
        }
    }

    @KafkaListener(topics = "order-events", groupId = "orderGroup")
    public void consumeOrderEvents(String message) {
        log.warn("*****IGNORE order-events*** TEST ORDER SERVICE CONSUMER -  Message received: {}", message);

    }
}
