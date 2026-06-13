package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.dto.AuditoriaResponse;
import br.edu.pucminas.academico.dto.PagedResponse;
import br.edu.pucminas.academico.util.PaginationSupport;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.model.AuditoriaEvento;
import br.edu.pucminas.academico.model.StatusAuditoriaEvento;
import br.edu.pucminas.academico.repository.AuditoriaEventoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditoriaService {

    private final AuditoriaEventoRepository auditoriaRepository;

    public AuditoriaService(AuditoriaEventoRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional
    public void registrarSucesso(AlunoCadastradoEvent evento, String tipoEvento, int tentativas,
                                 LocalDateTime processadoEm, long tempoMs) {
        salvarOuAtualizar(evento, tipoEvento, StatusAuditoriaEvento.PROCESSADO, tentativas, processadoEm, tempoMs, null);
    }

    @Transactional
    public void registrarFalha(AlunoCadastradoEvent evento, String tipoEvento, int tentativas,
                               LocalDateTime processadoEm, String mensagemErro) {
        salvarOuAtualizar(evento, tipoEvento, StatusAuditoriaEvento.FALHA_REPROCESSADA, tentativas, processadoEm, null, mensagemErro);
    }

    @Transactional
    public void registrarDlq(AlunoCadastradoEvent evento, String tipoEvento, int tentativas,
                             LocalDateTime processadoEm, String mensagemErro) {
        salvarOuAtualizar(evento, tipoEvento, StatusAuditoriaEvento.ENVIADO_PARA_DLQ, tentativas, processadoEm, null, mensagemErro);
    }

    private void salvarOuAtualizar(AlunoCadastradoEvent evento, String tipoEvento, StatusAuditoriaEvento status,
                                   int tentativas, LocalDateTime processadoEm, Long tempoMs, String mensagemErro) {
        AuditoriaEvento auditoria = auditoriaRepository.findByEventId(evento.getEventId())
                .orElse(new AuditoriaEvento());

        auditoria.setEventId(evento.getEventId());
        auditoria.setCorrelationId(evento.getCorrelationId());
        auditoria.setTipoEvento(tipoEvento);
        auditoria.setAlunoId(evento.getAlunoId());
        auditoria.setStatus(status);
        auditoria.setPublicadoEm(evento.getPublicadoEm());
        auditoria.setProcessadoEm(processadoEm);
        auditoria.setTempoProcessamentoMs(tempoMs);
        auditoria.setMensagemErro(mensagemErro);
        auditoria.setTentativas(tentativas);

        auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AuditoriaResponse> listarPaginado(int page, int size) {
        Pageable pageable = PaginationSupport.toPageable(page, size);
        return PaginationSupport.toPagedResponse(
                auditoriaRepository.findAllByOrderByProcessadoEmDesc(pageable),
                this::toResponse);
    }

    private AuditoriaResponse toResponse(AuditoriaEvento auditoria) {
        AuditoriaResponse response = new AuditoriaResponse();
        response.setId(auditoria.getId());
        response.setEventId(auditoria.getEventId());
        response.setCorrelationId(auditoria.getCorrelationId());
        response.setTipoEvento(auditoria.getTipoEvento());
        response.setAlunoId(auditoria.getAlunoId());
        response.setStatus(auditoria.getStatus() != null ? auditoria.getStatus().name() : null);
        response.setPublicadoEm(auditoria.getPublicadoEm());
        response.setProcessadoEm(auditoria.getProcessadoEm());
        response.setTempoProcessamentoMs(auditoria.getTempoProcessamentoMs());
        response.setMensagemErro(auditoria.getMensagemErro());
        response.setTentativas(auditoria.getTentativas());
        return response;
    }
}
