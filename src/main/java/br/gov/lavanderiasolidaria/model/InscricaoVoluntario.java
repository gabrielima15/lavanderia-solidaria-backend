package br.gov.lavanderiasolidaria.model;

import java.time.LocalDateTime;

import br.gov.lavanderiasolidaria.model.enums.AreaInteresse;
import br.gov.lavanderiasolidaria.model.enums.Disponibilidade;
import br.gov.lavanderiasolidaria.model.enums.StatusInscricao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inscricoes_voluntarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InscricaoVoluntario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AreaInteresse areaInteresse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Disponibilidade disponibilidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusInscricao status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = StatusInscricao.PENDENTE;
        }
        if (this.criadaEm == null) {
            this.criadaEm = LocalDateTime.now();
        }
    }
}
