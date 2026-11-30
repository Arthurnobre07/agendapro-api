package br.com.agendapro.repository;

import br.com.agendapro.entity.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByEstabelecimentoIdAndAtivoTrueOrderByNomeAsc(Long estabelecimentoId);

    List<Servico> findByEstabelecimentoIdAndCategoriaIdAndAtivoTrueOrderByNomeAsc(
            Long estabelecimentoId,
            Long categoriaId);

    @Query("""
            select s from Servico s
            join fetch s.categoria
            join fetch s.estabelecimento
            where s.id = :id
            """)
    Optional<Servico> findDetalhadoById(@Param("id") Long id);
}
