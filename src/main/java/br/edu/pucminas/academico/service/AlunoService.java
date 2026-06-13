package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.dto.AlunoRequest;
import br.edu.pucminas.academico.dto.AlunoResponse;
import br.edu.pucminas.academico.dto.PagedResponse;
import br.edu.pucminas.academico.util.PaginationSupport;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.exception.EmailJaCadastradoException;
import br.edu.pucminas.academico.model.Aluno;
import br.edu.pucminas.academico.repository.AlunoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AlunoService {

    private static final Logger log = LoggerFactory.getLogger(AlunoService.class);

    private final AlunoRepository alunoRepository;
    private final OutboxEventService outboxEventService;

    public AlunoService(AlunoRepository alunoRepository, OutboxEventService outboxEventService) {
        this.alunoRepository = alunoRepository;
        this.outboxEventService = outboxEventService;
    }

    @Transactional
    public AlunoResponse cadastrar(AlunoRequest request) {
        alunoRepository.findByEmail(request.getEmail()).ifPresent(a -> {
            throw new EmailJaCadastradoException(request.getEmail());
        });

        LocalDateTime agora = LocalDateTime.now();
        Aluno aluno = new Aluno(request.getNome(), request.getEmail(), agora);
        aluno = alunoRepository.save(aluno);

        UUID eventId = UUID.randomUUID();
        UUID correlationId = UUID.randomUUID();

        AlunoCadastradoEvent evento = new AlunoCadastradoEvent();
        evento.setEventId(eventId);
        evento.setCorrelationId(correlationId);
        evento.setAlunoId(aluno.getId());
        evento.setNome(aluno.getNome());
        evento.setEmail(aluno.getEmail());
        evento.setPublicadoEm(agora);
        evento.setForcarErro(request.isForcarErro());

        log.info("[API] Aluno salvo no H2 | alunoId={} | eventId={} | correlationId={}",
                aluno.getId(), eventId, correlationId);

        outboxEventService.salvarEventoAlunoCadastrado(evento);

        AlunoResponse response = new AlunoResponse();
        response.setId(aluno.getId());
        response.setNome(aluno.getNome());
        response.setEmail(aluno.getEmail());
        response.setCriadoEm(aluno.getCriadoEm());
        response.setEventId(eventId);
        response.setCorrelationId(correlationId);
        response.setMensagem("Aluno salvo e evento registrado na Outbox para publicação assíncrona.");
        return response;
    }

    @Transactional(readOnly = true)
    public PagedResponse<AlunoResponse> listarPaginado(int page, int size) {
        Pageable pageable = PaginationSupport.toPageable(page, size);
        return PaginationSupport.toPagedResponse(
                alunoRepository.findAllByOrderByCriadoEmDesc(pageable),
                this::toResponse);
    }

    private AlunoResponse toResponse(Aluno aluno) {
        AlunoResponse response = new AlunoResponse();
        response.setId(aluno.getId());
        response.setNome(aluno.getNome());
        response.setEmail(aluno.getEmail());
        response.setCriadoEm(aluno.getCriadoEm());
        return response;
    }
}
