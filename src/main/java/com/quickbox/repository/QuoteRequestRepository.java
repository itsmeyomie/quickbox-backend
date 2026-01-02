package com.quickbox.repository;

import com.quickbox.model.QuoteRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuoteRequestRepository extends JpaRepository<QuoteRequest, Long> {
    List<QuoteRequest> findByStatusOrderByCreatedAtDesc(QuoteRequest.QuoteStatus status);
    List<QuoteRequest> findByEmailOrderByCreatedAtDesc(String email);
    Optional<QuoteRequest> findById(Long id);
}



