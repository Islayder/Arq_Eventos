package br.edu.pucminas.academico.controller;

import br.edu.pucminas.academico.dto.PagedResponse;
import br.edu.pucminas.academico.dto.TentativaProcessamentoResponse;
import br.edu.pucminas.academico.service.TentativaProcessamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tentativas")
public class TentativaProcessamentoController {

    private final TentativaProcessamentoService tentativaProcessamentoService;

    public TentativaProcessamentoController(TentativaProcessamentoService tentativaProcessamentoService) {
        this.tentativaProcessamentoService = tentativaProcessamentoService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<TentativaProcessamentoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(tentativaProcessamentoService.listarPaginado(page, size));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<List<TentativaProcessamentoResponse>> listarPorEventId(@PathVariable UUID eventId) {
        return ResponseEntity.ok(tentativaProcessamentoService.listarPorEventId(eventId));
    }
}
