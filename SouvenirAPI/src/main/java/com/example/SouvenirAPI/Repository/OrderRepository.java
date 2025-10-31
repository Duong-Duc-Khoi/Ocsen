package com.example.SouvenirAPI.Repository;

import com.example.SouvenirAPI.Models.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
