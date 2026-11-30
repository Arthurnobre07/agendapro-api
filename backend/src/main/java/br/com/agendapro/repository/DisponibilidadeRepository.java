package br.com.agendapro.repository;

import br.com.agendapro.entity.DiaSemana;
import br.com.agendapro.entity.Disponibilidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Long> {

    List<Disponibilidade> findByVinculoIdAndAtivoTrueOrderByDiaSemanaAscHoraInicioAsc(Long vinculoId);

    List<Disponibilidade> findByVinculoIdAndDiaSemanaAndAtivoTrue(Long vinculoId, DiaSemana diaSemana);

    @Query("""
            select d from Disponibilidade d
            join fetch d.vinculo v
            join fetch v.profissional p
            join fetch p.usuario
            join fetch v.estabelecimento
            where d.id = :id
            """)
    Optional<Disponibilidade> findDetalhadoById(@Param("id") Long id);
}
