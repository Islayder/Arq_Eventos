package br.edu.pucminas.academico.repository;

import br.edu.pucminas.academico.model.StatusTentativaProcessamento;
import br.edu.pucminas.academico.model.TentativaProcessamentoEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TentativaProcessamentoEventoRepository extends JpaRepository<TentativaProcessamentoEvento, Long> {

    List<TentativaProcessamentoEvento> findByEventIdOrderByTentativaAscCriadoEmAsc(UUID eventId);

    Page<TentativaProcessamentoEvento> findAllByOrderByCriadoEmDesc(Pageable pageable);

    long countByStatus(StatusTentativaProcessamento status);
}
