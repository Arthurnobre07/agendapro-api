package br.com.agendapro.repository;

import br.com.agendapro.entity.CategoriaServico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaServicoRepository extends JpaRepository<CategoriaServico, Long> {
    List<CategoriaServico> findByEstabelecimentoIdAndAtivoTrueOrderByNomeAsc(Long estabelecimentoId);

    Optional<CategoriaServico> findByIdAndEstabelecimentoId(Long id, Long estabelecimentoId);
}
