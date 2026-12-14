package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AuditRecordRepository extends JpaRepository<AuditRecord,String> { List<AuditRecord> findByResourceTypeAndResourceIdOrderByCreatedAtDesc(String resourceType,String resourceId); }
