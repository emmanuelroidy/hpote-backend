package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProductRepository extends JpaRepository<Product,String> { List<Product> findByBusinessId(String businessId); }
