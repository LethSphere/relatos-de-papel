package com.relatos.orders.repository;

import com.relatos.orders.entity.BookOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<BookOrder, Long> {
    List<BookOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<BookOrder> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);
}
