package br.edu.pucminas.academico.repository;

import br.edu.pucminas.academico.model.AuditoriaEvento;
import br.edu.pucminas.academico.model.StatusAuditoriaEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AuditoriaEventoRepository extends JpaRepository<AuditoriaEvento, Long> {

    Page<AuditoriaEvento> findAllByOrderByProcessadoEmDesc(Pageable pageable);

    Optional<AuditoriaEvento> findByEventId(UUID eventId);

    long countByStatus(StatusAuditoriaEvento status);

    @Query("""
            SELECT AVG(a.tempoProcessamentoMs) FROM AuditoriaEvento a
            WHERE a.status = :status AND a.tempoProcessamentoMs IS NOT NULL
            """)
    Double findTempoMedioProcessamento(@Param("status") StatusAuditoriaEvento status);

    @Query("""
            SELECT MIN(a.tempoProcessamentoMs) FROM AuditoriaEvento a
            WHERE a.status = :status AND a.tempoProcessamentoMs IS NOT NULL
            """)
    Long findMenorTempoProcessamento(@Param("status") StatusAuditoriaEvento status);

    @Query("""
            SELECT MAX(a.tempoProcessamentoMs) FROM AuditoriaEvento a
            WHERE a.status = :status AND a.tempoProcessamentoMs IS NOT NULL
            """)
    Long findMaiorTempoProcessamento(@Param("status") StatusAuditoriaEvento status);
}
