package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.ParentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ParentOrderRepository extends JpaRepository<ParentOrder,String> {
 List<ParentOrder> findByCustomerId(String customerId);
 Optional<ParentOrder> findByCustomerIdAndIdempotencyKey(String customerId,String idempotencyKey);
}
