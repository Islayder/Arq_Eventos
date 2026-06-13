package br.edu.pucminas.academico.controller;

import br.edu.pucminas.academico.dto.ConsumerStatusResponse;
import br.edu.pucminas.academico.service.ConsumerControlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consumer")
public class ConsumerControlController {

    private final ConsumerControlService consumerControlService;

    public ConsumerControlController(ConsumerControlService consumerControlService) {
        this.consumerControlService = consumerControlService;
    }

    @GetMapping("/status")
    public ResponseEntity<ConsumerStatusResponse> status() {
        return ResponseEntity.ok(consumerControlService.consultarStatus());
    }

    @PostMapping("/pausar")
    public ResponseEntity<ConsumerStatusResponse> pausar() {
        consumerControlService.pausar();
        return ResponseEntity.ok(consumerControlService.consultarStatus());
    }

    @PostMapping("/retomar")
    public ResponseEntity<ConsumerStatusResponse> retomar() {
        consumerControlService.retomar();
        return ResponseEntity.ok(consumerControlService.consultarStatus());
    }
}
