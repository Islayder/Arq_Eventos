package br.edu.pucminas.academico.controller;

import br.edu.pucminas.academico.dto.DiagnosticoResponse;
import br.edu.pucminas.academico.service.DiagnosticoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diagnostico")
public class DiagnosticoController {

    private final DiagnosticoService diagnosticoService;

    public DiagnosticoController(DiagnosticoService diagnosticoService) {
        this.diagnosticoService = diagnosticoService;
    }

    @GetMapping
    public ResponseEntity<DiagnosticoResponse> diagnostico() {
        return ResponseEntity.ok(diagnosticoService.obterDiagnostico());
    }
}
