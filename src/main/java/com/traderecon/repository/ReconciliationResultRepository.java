package com.traderecon.repository;

import com.traderecon.model.ReconciliationResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReconciliationResultRepository extends MongoRepository<ReconciliationResult, String> {

    List<ReconciliationResult> findByStatus(String status);

    List<ReconciliationResult> findByReconciledAtBetween(LocalDateTime start, LocalDateTime end);

    long countByStatus(String status);
}