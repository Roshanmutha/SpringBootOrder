package com.roshanonjava.boot.controller;

import com.roshanonjava.boot.entity.Order;
import com.roshanonjava.boot.repository.OrderRepository;
import com.roshanonjava.boot.service.KafkaProducerService;
import com.roshanonjava.boot.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Objects;

@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    @Autowired
    public  OrderRepository orderRepository;

    @Autowired
    public OrderService orderService;

    @Autowired
    private CacheManager cacheManager;


    @Scheduled(fixedRate = 60000)
    public void clearAllCaches() {
        log.warn("<-----------------------Cleaning the caches ---------------->");
        cacheManager.getCacheNames()
                .forEach(name -> Objects.requireNonNull(cacheManager.getCache(name)).clear());
    }

    @GetMapping("/aftermath")
    public String afterAuthApp(){
        return "I am authenticated Resource !";

    }


    @PostMapping("/v1/order")
    @CachePut("orders")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order savedOrder = orderService.save(order);
        return ResponseEntity.ok(savedOrder);
    }


    @GetMapping("/v1/order")
    @Cacheable("orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.findAll());
    }


    @GetMapping("/v1/order/{id}")
    @Cacheable("orders")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orderService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PutMapping("/v1/order/{id}")
    @CacheEvict(value = "orders", key = "#id")
    public ResponseEntity<Order> updateOrder(
            @PathVariable Long id,
            @RequestBody Order orderDetails) {

        return orderService.findById(id)
                .map(order -> {
                    order.setProduct(orderDetails.getProduct());
                    order.setQuantity(orderDetails.getQuantity());
                    Order updatedOrder = orderRepository.save(order);
                    return ResponseEntity.ok(updatedOrder);
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/v1/order/{id}")
    @CacheEvict(value = "orders", key = "#id")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        if (!orderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
