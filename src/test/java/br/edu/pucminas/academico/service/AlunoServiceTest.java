package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.dto.AlunoRequest;
import br.edu.pucminas.academico.dto.AlunoResponse;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.exception.EmailJaCadastradoException;
import br.edu.pucminas.academico.model.Aluno;
import br.edu.pucminas.academico.repository.AlunoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlunoServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private OutboxEventService outboxEventService;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void cadastrarSalvaAlunoECriaEventoNaOutbox() {
        AlunoRequest request = new AlunoRequest();
        request.setNome("Joao Silva");
        request.setEmail("joao.silva@demo.local");
        request.setForcarErro(true);

        when(alunoRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(alunoRepository.save(any(Aluno.class))).thenAnswer(invocation -> {
            Aluno aluno = invocation.getArgument(0);
            aluno.setId(10L);
            return aluno;
        });

        AlunoResponse response = alunoService.cadastrar(request);

        assertEquals(10L, response.getId());
        assertEquals("Joao Silva", response.getNome());
        assertEquals("joao.silva@demo.local", response.getEmail());
        assertNotNull(response.getEventId());
        assertNotNull(response.getCorrelationId());

        ArgumentCaptor<AlunoCadastradoEvent> eventCaptor = ArgumentCaptor.forClass(AlunoCadastradoEvent.class);
        verify(outboxEventService).salvarEventoAlunoCadastrado(eventCaptor.capture());

        AlunoCadastradoEvent evento = eventCaptor.getValue();
        assertEquals(response.getEventId(), evento.getEventId());
        assertEquals(response.getCorrelationId(), evento.getCorrelationId());
        assertEquals(10L, evento.getAlunoId());
        assertEquals("Joao Silva", evento.getNome());
        assertEquals("joao.silva@demo.local", evento.getEmail());
        assertTrue(evento.isForcarErro());
    }

    @Test
    void cadastrarComEmailDuplicadoNaoSalvaNemCriaEvento() {
        AlunoRequest request = new AlunoRequest();
        request.setNome("Maria Souza");
        request.setEmail("maria.souza@demo.local");

        when(alunoRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(new Aluno()));

        assertThrows(EmailJaCadastradoException.class, () -> alunoService.cadastrar(request));

        verify(alunoRepository, never()).save(any(Aluno.class));
        verify(outboxEventService, never()).salvarEventoAlunoCadastrado(any(AlunoCadastradoEvent.class));
    }
}
