package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.TransportQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransportQuoteRepository extends JpaRepository<TransportQuote,String> { List<TransportQuote> findByRequestId(String requestId); }
