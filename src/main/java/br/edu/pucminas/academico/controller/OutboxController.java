package br.edu.pucminas.academico.controller;

import br.edu.pucminas.academico.dto.OutboxEventResponse;
import br.edu.pucminas.academico.dto.OutboxStatusResponse;
import br.edu.pucminas.academico.dto.PagedResponse;
import br.edu.pucminas.academico.service.OutboxEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/outbox")
public class OutboxController {

    private final OutboxEventService outboxEventService;

    public OutboxController(OutboxEventService outboxEventService) {
        this.outboxEventService = outboxEventService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<OutboxEventResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(outboxEventService.listarPaginado(page, size));
    }

    @GetMapping("/status")
    public ResponseEntity<OutboxStatusResponse> status() {
        return ResponseEntity.ok(outboxEventService.obterStatusResumo());
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<OutboxEventResponse> buscarPorEventId(@PathVariable UUID eventId) {
        return ResponseEntity.ok(outboxEventService.buscarPorEventIdOuLancar(eventId));
    }
}
