package com.spiceroute.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    List<FoodOrder> findByStatusNotOrderByPlacedAtAsc(OrderStatus status);

    List<FoodOrder> findAllByOrderByPlacedAtDesc();
}
