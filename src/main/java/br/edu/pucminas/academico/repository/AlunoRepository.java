package br.edu.pucminas.academico.repository;

import br.edu.pucminas.academico.model.Aluno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Optional<Aluno> findByEmail(String email);

    Page<Aluno> findAllByOrderByCriadoEmDesc(Pageable pageable);
}
