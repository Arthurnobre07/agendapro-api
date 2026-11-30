package br.com.agendapro.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "profissionais")
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Size(max = 500)
    @Column(length = 500)
    private String bio;

    @Size(max = 120)
    @Column(length = 120)
    private String especialidade;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    protected Profissional() {
    }

    public Profissional(Usuario usuario, String bio, String especialidade) {
        this.usuario = usuario;
        this.bio = bio;
        this.especialidade = especialidade;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getBio() {
        return bio;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void atualizar(String bio, String especialidade) {
        this.bio = bio;
        this.especialidade = especialidade;
    }

    public void desativar() {
        this.ativo = false;
    }
}
