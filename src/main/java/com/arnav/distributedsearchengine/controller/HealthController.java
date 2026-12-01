package com.arnav.distributedsearchengine.controller;

import com.arnav.distributedsearchengine.repository.DocumentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    private final DocumentRepository documentRepository;

    public HealthController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @GetMapping({"/", "/health"})
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "distributed-search-engine",
                "totalDocuments", documentRepository.count(),
                "indexedDocuments", documentRepository.countByIsIndexedTrue()
        );
    }
}
