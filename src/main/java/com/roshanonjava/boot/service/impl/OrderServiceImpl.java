package com.roshanonjava.boot.service.impl;

import com.roshanonjava.boot.dto.OrderEvent;
import com.roshanonjava.boot.entity.Order;
import com.roshanonjava.boot.repository.OrderRepository;
import com.roshanonjava.boot.service.KafkaProducerService;
import com.roshanonjava.boot.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final OrderRepository repo;

    @Autowired
    public ObjectMapper objectMapper;

    @Autowired
    public KafkaProducerService producerService;

    public OrderServiceImpl(OrderRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.DEFAULT, timeout = 10)
    public Order save(Order order) {
        log.warn("Saving order: {}", order);
        Order orderSaved =repo.save(order);
        orderSaved.setOrderStatus(OrderEvent.ORDER_CREATED.name());
        repo.save(orderSaved);
        String jsonString = objectMapper.writeValueAsString(orderSaved);
        producerService.sendMessage(jsonString);
        return orderSaved;
    }

    @Override
    public Optional<Order> findById(Long id) { return repo.findById(id); }

    @Override
    public List<Order> findAll() { return repo.findAll(); }

    @Override
    public void delete(Long id) { repo.deleteById(id); }
}