package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.dto.AlunoRequest;
import br.edu.pucminas.academico.dto.CargaAlunosResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CargaTesteService {

    private static final Logger log = LoggerFactory.getLogger(CargaTesteService.class);
    private static final int QUANTIDADE_MAXIMA = 100;

    private final AlunoService alunoService;

    public CargaTesteService(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    public CargaAlunosResponse criarAlunosEmLote(int quantidadeSolicitada) {
        if (quantidadeSolicitada < 1 || quantidadeSolicitada > QUANTIDADE_MAXIMA) {
            throw new IllegalArgumentException(
                    "Quantidade deve estar entre 1 e " + QUANTIDADE_MAXIMA + " (recebido: " + quantidadeSolicitada + ")");
        }

        log.info("[CARGA] Iniciando criação de {} alunos (demonstração acadêmica)", quantidadeSolicitada);

        int criados = 0;
        for (int i = 0; i < quantidadeSolicitada; i++) {
            String sufixo = UUID.randomUUID().toString().substring(0, 8);
            AlunoRequest request = new AlunoRequest();
            request.setNome("Aluno Carga " + sufixo);
            request.setEmail("carga." + sufixo + "@teste.local");
            request.setForcarErro(false);
            alunoService.cadastrar(request);
            criados++;
        }

        log.info("[CARGA] Concluído | criados={}", criados);

        CargaAlunosResponse response = new CargaAlunosResponse();
        response.setQuantidadeSolicitada(quantidadeSolicitada);
        response.setQuantidadeCriada(criados);
        response.setMensagem("Alunos criados e eventos registrados na Outbox");
        return response;
    }
}
