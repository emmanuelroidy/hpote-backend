package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.BusinessMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BusinessMemberRepository extends JpaRepository<BusinessMember,String> {
 List<BusinessMember> findByBusinessId(String businessId);
 Optional<BusinessMember> findByBusinessIdAndUserId(String businessId,String userId);
 List<BusinessMember> findByUserIdAndStatus(String userId,String status);
}
