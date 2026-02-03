package com.traderecon.controller;

import com.traderecon.model.ReconciliationResult;
import com.traderecon.repository.ReconciliationResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {

    private final ReconciliationResultRepository reconciliationResultRepository;

    @GetMapping
    public ResponseEntity<List<ReconciliationResult>> getAllResults() {
        return ResponseEntity.ok(reconciliationResultRepository.findAll());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ReconciliationResult>> getResultsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(reconciliationResultRepository.findByStatus(status));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getReconciliationStats() {
        long total = reconciliationResultRepository.count();
        long matched = reconciliationResultRepository.countByStatus("MATCHED");
        long discrepancies = reconciliationResultRepository.countByStatus("DISCREPANCY");

        double accuracy = total > 0 ? (matched * 100.0 / total) : 0.0;

        return ResponseEntity.ok(Map.of(
                "totalReconciliations", total,
                "matched", matched,
                "discrepancies", discrepancies,
                "accuracyRate", String.format("%.2f%%", accuracy),
                "timestamp", LocalDateTime.now()
        ));
    }
}