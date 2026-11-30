package br.com.agendapro.repository;

import br.com.agendapro.entity.ProfissionalServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfissionalServicoRepository extends JpaRepository<ProfissionalServico, Long> {

    List<ProfissionalServico> findByVinculoIdAndAtivoTrue(Long vinculoId);

    boolean existsByVinculoIdAndServicoId(Long vinculoId, Long servicoId);

    /** Quem oferece o serviço hoje: oferta ativa e vínculo ativo. */
    @Query("""
            select ps from ProfissionalServico ps
            join fetch ps.servico s
            join fetch ps.vinculo v
            join fetch v.profissional p
            join fetch p.usuario u
            where s.id = :servicoId
              and s.ativo = true
              and ps.ativo = true
              and v.status = br.com.agendapro.entity.StatusVinculo.ATIVO
              and v.estabelecimento.ativo = true
            order by u.nome
            """)
    List<ProfissionalServico> findOfertasDoServico(@Param("servicoId") Long servicoId);

    @Query("""
            select ps from ProfissionalServico ps
            join fetch ps.servico s
            join fetch s.categoria
            join fetch ps.vinculo v
            join fetch v.profissional p
            join fetch p.usuario
            join fetch v.estabelecimento
            where ps.id = :id
            """)
    Optional<ProfissionalServico> findDetalhadoById(@Param("id") Long id);
}
