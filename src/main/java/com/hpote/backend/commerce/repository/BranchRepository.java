package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BranchRepository extends JpaRepository<Branch,String> { List<Branch> findByBusinessId(String businessId); }
