package br.edu.pucminas.academico.controller;

import br.edu.pucminas.academico.dto.EventoStatusResponse;
import br.edu.pucminas.academico.service.EventoStatusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos")
public class EventoStatusController {

    private final EventoStatusService eventoStatusService;

    public EventoStatusController(EventoStatusService eventoStatusService) {
        this.eventoStatusService = eventoStatusService;
    }

    @GetMapping("/status")
    public ResponseEntity<EventoStatusResponse> status() {
        return ResponseEntity.ok(eventoStatusService.obterResumo());
    }
}
