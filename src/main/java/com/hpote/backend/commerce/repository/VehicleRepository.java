package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface VehicleRepository extends JpaRepository<Vehicle,String> { List<Vehicle> findByProviderId(String providerId); }
