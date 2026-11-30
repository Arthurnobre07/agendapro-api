package br.com.agendapro.repository;

import br.com.agendapro.dto.ClienteResumoResponse;
import br.com.agendapro.entity.Agendamento;
import br.com.agendapro.entity.StatusAgendamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    @Query("""
            select a from Agendamento a
            join fetch a.cliente
            join fetch a.oferta o
            join fetch o.servico
            join fetch o.vinculo v
            join fetch v.estabelecimento
            join fetch v.profissional p
            join fetch p.usuario
            where a.id = :id
            """)
    Optional<Agendamento> findDetalhadoById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"cliente", "oferta.servico", "oferta.vinculo.estabelecimento",
            "oferta.vinculo.profissional.usuario"})
    Page<Agendamento> findByClienteIdAndStatusInAndInicioBetween(
            Long clienteId, Collection<StatusAgendamento> status,
            LocalDateTime de, LocalDateTime ate, Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "oferta.servico", "oferta.vinculo.estabelecimento",
            "oferta.vinculo.profissional.usuario"})
    Page<Agendamento> findByOfertaVinculoProfissionalIdAndStatusInAndInicioBetween(
            Long profissionalId, Collection<StatusAgendamento> status,
            LocalDateTime de, LocalDateTime ate, Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "oferta.servico", "oferta.vinculo.estabelecimento",
            "oferta.vinculo.profissional.usuario"})
    Page<Agendamento> findByOfertaVinculoEstabelecimentoIdAndStatusInAndInicioBetween(
            Long estabelecimentoId, Collection<StatusAgendamento> status,
            LocalDateTime de, LocalDateTime ate, Pageable pageable);

    @Query("""
            select a from Agendamento a
            where a.oferta.vinculo.profissional.id = :profissionalId
              and a.status in :status
              and a.inicio < :fim
              and a.fim > :inicio
            """)
    List<Agendamento> findSobrepostosDoProfissional(
            @Param("profissionalId") Long profissionalId,
            @Param("status") Collection<StatusAgendamento> status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            select a from Agendamento a
            where a.cliente.id = :clienteId
              and a.status in :status
              and a.inicio < :fim
              and a.fim > :inicio
            """)
    List<Agendamento> findSobrepostosDoCliente(
            @Param("clienteId") Long clienteId,
            @Param("status") Collection<StatusAgendamento> status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            select new br.com.agendapro.dto.ClienteResumoResponse(
                c.id, c.nome, c.email, c.telefone, count(a), max(a.inicio))
            from Agendamento a
            join a.cliente c
            where a.oferta.vinculo.estabelecimento.id = :estabelecimentoId
            group by c.id, c.nome, c.email, c.telefone
            order by c.nome
            """)
    List<ClienteResumoResponse> resumirClientes(@Param("estabelecimentoId") Long estabelecimentoId);
}
