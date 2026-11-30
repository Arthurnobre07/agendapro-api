package br.com.agendapro.repository;

import br.com.agendapro.entity.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    @Query("""
            select p from Profissional p
            join fetch p.usuario
            where p.usuario.id = :usuarioId
            """)
    Optional<Profissional> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("""
            select p from Profissional p
            join fetch p.usuario u
            where lower(u.email) = lower(:email)
            """)
    Optional<Profissional> findByUsuarioEmailIgnoreCase(@Param("email") String email);

    boolean existsByUsuarioId(Long usuarioId);

    @Query("""
            select p from Profissional p
            join fetch p.usuario
            where p.id = :id
            """)
    Optional<Profissional> findDetalhadoById(@Param("id") Long id);

    /** Trava a linha até o fim da transação para serializar reservas concorrentes. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Profissional p where p.id = :id")
    Optional<Profissional> travarPorId(@Param("id") Long id);
}
