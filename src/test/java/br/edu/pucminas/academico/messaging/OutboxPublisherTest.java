package br.edu.pucminas.academico.messaging;

import br.edu.pucminas.academico.config.OutboxProperties;
import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.model.OutboxEvent;
import br.edu.pucminas.academico.model.StatusOutboxEvent;
import br.edu.pucminas.academico.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxPublisherTest {

    @Mock
    private OutboxEventRepository outboxEventRepository;

    @Mock
    private AlunoEventProducer eventProducer;

    @Spy
    private ObjectMapper objectMapper = objectMapper();

    @Spy
    private OutboxProperties outboxProperties = new OutboxProperties();

    @InjectMocks
    private OutboxPublisher outboxPublisher;

    @Test
    void publicarEventosPendentesPublicaMensagemEMarcaOutboxComoPublicado() throws Exception {
        AlunoCadastradoEvent evento = new AlunoCadastradoEvent();
        evento.setEventId(UUID.randomUUID());
        evento.setCorrelationId(UUID.randomUUID());
        evento.setAlunoId(99L);
        evento.setNome("Aluno Teste");
        evento.setEmail("aluno.teste@demo.local");
        evento.setPublicadoEm(LocalDateTime.now());

        OutboxEvent outbox = new OutboxEvent();
        outbox.setEventId(evento.getEventId());
        outbox.setCorrelationId(evento.getCorrelationId());
        outbox.setTipoEvento("AlunoCadastradoEvent");
        outbox.setAggregateType("Aluno");
        outbox.setAggregateId(evento.getAlunoId());
        outbox.setRoutingKey(RabbitMQConfig.ROUTING_KEY);
        outbox.setPayload(objectMapper.writeValueAsString(evento));
        outbox.setStatus(StatusOutboxEvent.PENDENTE);
        outbox.setTentativasPublicacao(0);
        outbox.setCriadoEm(LocalDateTime.now());
        outbox.setMensagemErro("erro anterior");

        when(outboxEventRepository.findByStatusInOrderByCriadoEmAsc(anyList(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(outbox)));

        outboxPublisher.publicarEventosPendentes();

        ArgumentCaptor<AlunoCadastradoEvent> eventCaptor = ArgumentCaptor.forClass(AlunoCadastradoEvent.class);
        verify(eventProducer).publicarAlunoCadastrado(eventCaptor.capture());
        assertEquals(evento.getEventId(), eventCaptor.getValue().getEventId());

        verify(outboxEventRepository).save(outbox);
        assertEquals(StatusOutboxEvent.PUBLICADO, outbox.getStatus());
        assertNotNull(outbox.getPublicadoEm());
        assertNotNull(outbox.getUltimaTentativaEm());
        assertNull(outbox.getMensagemErro());
    }

    private static ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
