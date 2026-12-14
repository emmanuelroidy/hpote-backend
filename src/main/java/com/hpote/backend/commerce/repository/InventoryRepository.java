package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface InventoryRepository extends JpaRepository<Inventory,String> {
 List<Inventory> findByBranchId(String branchId);
 Optional<Inventory> findByBranchIdAndVariantId(String branchId,String variantId);

 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select inventory from Inventory inventory where inventory.branchId = :branchId and inventory.variantId = :variantId")
 Optional<Inventory> findByBranchIdAndVariantIdForUpdate(
  @Param("branchId") String branchId,@Param("variantId") String variantId);
}
