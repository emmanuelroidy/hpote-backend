package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProductVariantRepository extends JpaRepository<ProductVariant,String> { List<ProductVariant> findByProductId(String productId); }
