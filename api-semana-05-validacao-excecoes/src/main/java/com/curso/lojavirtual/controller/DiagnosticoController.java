package com.curso.lojavirtual.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/diagnostico")
@ConditionalOnProperty(name = "app.diagnostico.habilitado", havingValue = "true")
public class DiagnosticoController {

    @GetMapping("/erro-interno")
    public String simularErroInterno() {
        throw new IllegalStateException(
                "Falha ao executar SELECT * FROM usuarios em db-prod-01:5432 (connection refused)");
    }
}
