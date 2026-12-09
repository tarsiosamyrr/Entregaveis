package com.curso.lojavirtual.controller;

import com.curso.lojavirtual.repository.CategoriaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@Tag(name = "Health", description = "Situação da API e do banco")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final CategoriaRepository categoriaRepository;

    public HealthController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping("/health")
    @Operation(summary = "Status da API e da conexão com o banco (público)")
    public ResponseEntity<Map<String, String>> health() {
        try {
            categoriaRepository.count();
            return ResponseEntity.ok(Map.of("status", "UP", "database", "UP", "timestamp", Instant.now().toString()));
        } catch (Exception e) {
            log.error("Health check: banco indisponível", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", "DOWN", "database", "DOWN", "timestamp", Instant.now().toString()));
        }
    }
}
