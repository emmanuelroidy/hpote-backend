package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.ServiceListing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ServiceListingRepository extends JpaRepository<ServiceListing,String> {
 List<ServiceListing> findByProviderUserId(String providerUserId);
 List<ServiceListing> findByStatusAndProfessionId(String status,String professionId);
 List<ServiceListing> findByStatus(String status);
}
