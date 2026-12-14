package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrderItemRepository extends JpaRepository<OrderItem,String> { List<OrderItem> findBySellerOrderId(String sellerOrderId); }
