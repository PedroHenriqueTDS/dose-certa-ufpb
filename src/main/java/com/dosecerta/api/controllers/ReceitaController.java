package com.dosecerta.api.controllers;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.services.ReceitaNaoEncontradaException;
import com.dosecerta.api.services.ReceitaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/receitas")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @PostMapping("/fixar")
    public ResponseEntity<?> fixar(@RequestBody FixarReceitaRequest request) {
        try {
            ReceitaEntity receita = receitaService.fixarReceita(request.pacienteId(), request.urlImagem());
            return ResponseEntity.status(HttpStatus.CREATED).body(receita);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/paciente/{pacienteId}/fixada")
    public ResponseEntity<?> obterFixada(@PathVariable Long pacienteId) {
        try {
            return ResponseEntity.ok(receitaService.obterReceitaFixada(pacienteId));
        } catch (ReceitaNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
