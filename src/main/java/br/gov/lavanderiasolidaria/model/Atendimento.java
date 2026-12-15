package br.gov.lavanderiasolidaria.model;

import java.time.LocalDateTime;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_atendimento")
@NoArgsConstructor
@Getter
@Setter
public class Atendimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "data_entrada", nullable = false)
    private LocalDateTime dataEntrada;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_lavagem", nullable = false, length = 30)
    private StatusLavagem statusLavagem;

    @Column(name = "peso_kg", nullable = false)
    private Double pesoKg;

    @Column(name = "qtde_roupa", nullable = false)
    private Integer quantidadeRoupas;

    @Column(name = "data_entrega")
    private LocalDateTime dataEntrega;

    @Column(name = "observacao", length = 1000)
    private String observacoes;

    @ManyToOne(optional = false)
    @JoinColumn(name = "beneficiario_id", nullable = false)
    private Beneficiario beneficiario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_registro_id", nullable = false)
    private Usuario usuarioRegistro;

    @ManyToOne
    @JoinColumn(name = "usuario_entrega_id")
    private Usuario usuarioEntrega;

    @OneToOne
    @JoinColumn(name = "agendamento_id")
    private Agendamento agendamento;
}
