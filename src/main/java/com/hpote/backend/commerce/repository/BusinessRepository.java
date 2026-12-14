package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BusinessRepository extends JpaRepository<Business,String> {
 List<Business> findByOwnerId(String ownerId);
 List<Business> findByStatus(String status);
 long countByStatus(String status);
}
