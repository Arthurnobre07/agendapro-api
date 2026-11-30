package br.com.agendapro.repository;

import br.com.agendapro.entity.BloqueioHorario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BloqueioHorarioRepository extends JpaRepository<BloqueioHorario, Long> {

    List<BloqueioHorario> findByVinculoIdOrderByInicioAsc(Long vinculoId);

    @Query("""
            select b from BloqueioHorario b
            where b.vinculo.id = :vinculoId
              and b.inicio < :fim
              and b.fim > :inicio
            order by b.inicio asc
            """)
    List<BloqueioHorario> findSobrepostos(
            @Param("vinculoId") Long vinculoId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            select b from BloqueioHorario b
            join fetch b.vinculo v
            join fetch v.profissional p
            join fetch p.usuario
            join fetch v.estabelecimento
            where b.id = :id
            """)
    Optional<BloqueioHorario> findDetalhadoById(@Param("id") Long id);
}
