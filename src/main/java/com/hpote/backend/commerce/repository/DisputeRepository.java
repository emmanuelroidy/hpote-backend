package com.hpote.backend.commerce.repository;

import com.hpote.backend.commerce.model.Dispute;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisputeRepository extends JpaRepository<Dispute,String> {
 Page<Dispute> findByStatusIn(java.util.Collection<String> statuses, Pageable pageable);
}
