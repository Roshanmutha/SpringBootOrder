package com.roshanonjava.boot.repository;

import com.roshanonjava.boot.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // custom query methods if needed
}
