package br.edu.pucminas.academico.controller;

import br.edu.pucminas.academico.dto.CargaAlunosResponse;
import br.edu.pucminas.academico.service.CargaTesteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/testes")
public class CargaTesteController {

    private final CargaTesteService cargaTesteService;

    public CargaTesteController(CargaTesteService cargaTesteService) {
        this.cargaTesteService = cargaTesteService;
    }

    @PostMapping("/carga/alunos")
    public ResponseEntity<CargaAlunosResponse> cargaAlunos(
            @RequestParam(defaultValue = "10") int quantidade) {
        CargaAlunosResponse response = cargaTesteService.criarAlunosEmLote(quantidade);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
