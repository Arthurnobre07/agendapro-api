package br.com.agendapro.repository;

import br.com.agendapro.entity.ProfissionalEstabelecimento;
import br.com.agendapro.entity.StatusVinculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProfissionalEstabelecimentoRepository extends JpaRepository<ProfissionalEstabelecimento, Long> {

    List<ProfissionalEstabelecimento> findByProfissionalIdAndStatus(Long profissionalId, StatusVinculo status);

    @Query("""
            select pe from ProfissionalEstabelecimento pe
            join fetch pe.profissional p
            join fetch p.usuario
            join fetch pe.estabelecimento
            join fetch pe.criadoPor
            where pe.profissional.id = :profissionalId
              and pe.status = :status
            order by pe.estabelecimento.nome asc
            """)
    List<ProfissionalEstabelecimento> findAtivosDetalhados(
            @Param("profissionalId") Long profissionalId,
            @Param("status") StatusVinculo status);

    List<ProfissionalEstabelecimento> findByEstabelecimentoIdAndStatus(Long estabelecimentoId, StatusVinculo status);

    boolean existsByProfissionalIdAndEstabelecimentoIdAndStatusIn(
            Long profissionalId,
            Long estabelecimentoId,
            Collection<StatusVinculo> statuses);

    Optional<ProfissionalEstabelecimento> findByIdAndProfissionalId(Long id, Long profissionalId);

    @Query("""
            select pe from ProfissionalEstabelecimento pe
            join fetch pe.profissional p
            join fetch p.usuario
            join fetch pe.estabelecimento
            join fetch pe.criadoPor
            where pe.id = :id
            """)
    Optional<ProfissionalEstabelecimento> findDetalhadoById(@Param("id") Long id);

    @Query("""
            select pe from ProfissionalEstabelecimento pe
            join fetch pe.profissional p
            join fetch p.usuario
            join fetch pe.estabelecimento
            join fetch pe.criadoPor
            where pe.profissional.id = :profissionalId
              and pe.status = :status
              and pe.origem = br.com.agendapro.entity.OrigemVinculo.CONVITE
            """)
    List<ProfissionalEstabelecimento> findConvitesPendentes(
            @Param("profissionalId") Long profissionalId,
            @Param("status") StatusVinculo status);

    List<ProfissionalEstabelecimento> findByEstabelecimentoIdAndStatusAndOrigem(
            Long estabelecimentoId,
            StatusVinculo status,
            br.com.agendapro.entity.OrigemVinculo origem);
}
