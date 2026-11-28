package com.spiceroute.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    List<FoodOrder> findByStatusNotInOrderByPlacedAtAsc(List<OrderStatus> statuses);

    List<FoodOrder> findByStatusNotOrderByPlacedAtDesc(OrderStatus status);

    long countByStatus(OrderStatus status);
}
