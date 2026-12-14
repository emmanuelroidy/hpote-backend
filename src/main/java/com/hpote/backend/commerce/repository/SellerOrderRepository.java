package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.SellerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SellerOrderRepository extends JpaRepository<SellerOrder,String> {
 List<SellerOrder> findByParentOrderId(String parentOrderId);
 List<SellerOrder> findByBusinessIdIn(List<String> businessIds);
}
