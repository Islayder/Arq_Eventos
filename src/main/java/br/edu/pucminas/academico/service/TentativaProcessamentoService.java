package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.dto.PagedResponse;
import br.edu.pucminas.academico.dto.TentativaProcessamentoResponse;
import br.edu.pucminas.academico.util.PaginationSupport;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.model.StatusTentativaProcessamento;
import br.edu.pucminas.academico.model.TentativaProcessamentoEvento;
import br.edu.pucminas.academico.repository.TentativaProcessamentoEventoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TentativaProcessamentoService {

    private final TentativaProcessamentoEventoRepository repository;

    public TentativaProcessamentoService(TentativaProcessamentoEventoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void registrarInicio(AlunoCadastradoEvent evento, int tentativa) {
        salvar(evento, tentativa, StatusTentativaProcessamento.PROCESSAMENTO_INICIADO, null);
    }

    @Transactional
    public void registrarSucesso(AlunoCadastradoEvent evento, int tentativa) {
        salvar(evento, tentativa, StatusTentativaProcessamento.PROCESSADO_COM_SUCESSO, null);
    }

    @Transactional
    public void registrarFalha(AlunoCadastradoEvent evento, int tentativa, String erro) {
        salvar(evento, tentativa, StatusTentativaProcessamento.FALHA_NA_TENTATIVA, erro);
    }

    @Transactional
    public void registrarRetry(AlunoCadastradoEvent evento, int proximaTentativa, String erro) {
        int tentativaAtual = proximaTentativa - 1;
        String mensagem = erro != null
                ? erro + " | agendado retry para tentativa " + proximaTentativa
                : "Agendado retry para tentativa " + proximaTentativa;
        salvar(evento, tentativaAtual, StatusTentativaProcessamento.ENVIADO_PARA_RETRY, mensagem);
    }

    @Transactional
    public void registrarDlq(AlunoCadastradoEvent evento, int tentativa, String erro) {
        salvar(evento, tentativa, StatusTentativaProcessamento.ENVIADO_PARA_DLQ, erro);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TentativaProcessamentoResponse> listarPaginado(int page, int size) {
        Pageable pageable = PaginationSupport.toPageable(page, size);
        return PaginationSupport.toPagedResponse(
                repository.findAllByOrderByCriadoEmDesc(pageable),
                this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<TentativaProcessamentoResponse> listarPorEventId(UUID eventId) {
        return repository.findByEventIdOrderByTentativaAscCriadoEmAsc(eventId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long contarTotalRegistradas() {
        return repository.count();
    }

    @Transactional(readOnly = true)
    public long contarRetriesRegistrados() {
        return repository.countByStatus(StatusTentativaProcessamento.ENVIADO_PARA_RETRY);
    }

    private void salvar(AlunoCadastradoEvent evento, int tentativa, StatusTentativaProcessamento status, String erro) {
        TentativaProcessamentoEvento registro = new TentativaProcessamentoEvento();
        registro.setEventId(evento.getEventId());
        registro.setCorrelationId(evento.getCorrelationId());
        registro.setAlunoId(evento.getAlunoId());
        registro.setTentativa(tentativa);
        registro.setStatus(status);
        registro.setMensagemErro(erro);
        registro.setCriadoEm(LocalDateTime.now());
        repository.save(registro);
    }

    private TentativaProcessamentoResponse toResponse(TentativaProcessamentoEvento registro) {
        TentativaProcessamentoResponse response = new TentativaProcessamentoResponse();
        response.setId(registro.getId());
        response.setEventId(registro.getEventId());
        response.setCorrelationId(registro.getCorrelationId());
        response.setAlunoId(registro.getAlunoId());
        response.setTentativa(registro.getTentativa());
        response.setStatus(registro.getStatus().name());
        response.setMensagemErro(registro.getMensagemErro());
        response.setCriadoEm(registro.getCriadoEm());
        return response;
    }
}
