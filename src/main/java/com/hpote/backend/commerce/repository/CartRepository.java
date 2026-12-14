package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CartRepository extends JpaRepository<Cart,String> { Optional<Cart> findByUserIdAndStatus(String userId,String status); }
