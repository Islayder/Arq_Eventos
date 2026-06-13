package br.edu.pucminas.academico.repository;

import br.edu.pucminas.academico.model.OutboxEvent;
import br.edu.pucminas.academico.model.StatusOutboxEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    Page<OutboxEvent> findByStatusInOrderByCriadoEmAsc(Collection<StatusOutboxEvent> status, Pageable pageable);

    Optional<OutboxEvent> findByEventId(UUID eventId);

    Page<OutboxEvent> findAllByOrderByCriadoEmDesc(Pageable pageable);

    long countByStatus(StatusOutboxEvent status);
}
