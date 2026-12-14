package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Fulfilment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FulfilmentRepository extends JpaRepository<Fulfilment,String> { List<Fulfilment> findBySellerOrderId(String sellerOrderId); }
