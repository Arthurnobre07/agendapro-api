package br.com.agendapro.repository;

import br.com.agendapro.entity.Avaliacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    boolean existsByAgendamentoId(Long agendamentoId);

    @EntityGraph(attributePaths = {"agendamento.cliente", "agendamento.oferta.servico",
            "agendamento.oferta.vinculo.profissional.usuario"})
    Page<Avaliacao> findByAgendamentoOfertaVinculoEstabelecimentoId(Long estabelecimentoId, Pageable pageable);

    @Query("""
            select avg(av.nota) from Avaliacao av
            where av.agendamento.oferta.vinculo.estabelecimento.id = :estabelecimentoId
            """)
    Double mediaDoEstabelecimento(@Param("estabelecimentoId") Long estabelecimentoId);

    @Query("select av.agendamento.id from Avaliacao av where av.agendamento.id in :ids")
    List<Long> idsAvaliados(@Param("ids") Collection<Long> ids);
}
