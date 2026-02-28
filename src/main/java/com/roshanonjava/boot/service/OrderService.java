package com.roshanonjava.boot.service;

import com.roshanonjava.boot.entity.Order;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    void delete(Long id);
}