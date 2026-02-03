package com.traderecon.controller;

import com.traderecon.model.Discrepancy;
import com.traderecon.repository.DiscrepancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discrepancies")
@RequiredArgsConstructor
public class DiscrepancyController {

    private final DiscrepancyRepository discrepancyRepository;

    @GetMapping
    public ResponseEntity<List<Discrepancy>> getAllDiscrepancies() {
        return ResponseEntity.ok(discrepancyRepository.findAll());
    }

    @GetMapping("/open")
    public ResponseEntity<List<Discrepancy>> getOpenDiscrepancies() {
        return ResponseEntity.ok(discrepancyRepository.findByStatus("OPEN"));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<Discrepancy>> getDiscrepanciesBySeverity(@PathVariable String severity) {
        return ResponseEntity.ok(discrepancyRepository.findBySeverity(severity));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Discrepancy>> getDiscrepanciesByType(@PathVariable String type) {
        return ResponseEntity.ok(discrepancyRepository.findByType(type));
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<Map<String, String>> resolveDiscrepancy(
            @PathVariable String id,
            @RequestBody Map<String, String> resolution) {

        return discrepancyRepository.findById(id)
                .map(discrepancy -> {
                    discrepancy.setStatus("RESOLVED");
                    discrepancy.setResolvedAt(LocalDateTime.now());
                    discrepancy.setResolvedBy(resolution.getOrDefault("resolvedBy", "System"));
                    discrepancy.setResolution(resolution.getOrDefault("resolution", "Manually resolved"));
                    discrepancyRepository.save(discrepancy);

                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Discrepancy resolved",
                            "discrepancyId", id
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDiscrepancyStats() {
        long total = discrepancyRepository.count();
        long open = discrepancyRepository.countByStatus("OPEN");
        long resolved = discrepancyRepository.countByStatus("RESOLVED");

        return ResponseEntity.ok(Map.of(
                "totalDiscrepancies", total,
                "open", open,
                "resolved", resolved,
                "resolutionRate", total > 0 ? String.format("%.2f%%", (resolved * 100.0 / total)) : "0.00%",
                "timestamp", LocalDateTime.now()
        ));
    }
}