package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CartItemRepository extends JpaRepository<CartItem,String> { List<CartItem> findByCartId(String cartId); }
