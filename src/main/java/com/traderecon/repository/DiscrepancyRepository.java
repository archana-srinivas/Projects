package com.traderecon.repository;

import com.traderecon.model.Discrepancy;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscrepancyRepository extends MongoRepository<Discrepancy, String> {

    List<Discrepancy> findByStatus(String status);

    List<Discrepancy> findBySeverity(String severity);

    List<Discrepancy> findByType(String type);

    long countByStatus(String status);
}