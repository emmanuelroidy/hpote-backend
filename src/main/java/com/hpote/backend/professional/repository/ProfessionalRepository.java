package com.hpote.backend.professional.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;
import com.hpote.backend.professional.models.ProfessionalProfile;


/**
 * Repository for ProfessionalProfile entity
 */
public interface ProfessionalRepository extends JpaRepository<ProfessionalProfile, String> {
    java.util.List<ProfessionalProfile> findByIsVerifiedFalse();

    /**
     * Find professional profile by user ID
     * @param userId the user ID
     * @return Optional<ProfessionalProfile>
     */
    Optional<ProfessionalProfile> findByUserId(String userId);

    @Query("""
            select distinct profile
            from ProfessionalProfile profile
            join profile.user.professions profession
            where profession.id = :professionId
              and profile.isAvailable = true
              and profile.user.enabled = true
            """)
    List<ProfessionalProfile> findAvailableByProfessionId(
            @Param("professionId") String professionId);

}
