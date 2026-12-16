package com.nerdev.auxcorretor.model;

import com.nerdev.auxcorretor.model.enums.CompartilhamentoImovelEnum;
import com.nerdev.auxcorretor.model.enums.FinalidadeImovelEnum;
import com.nerdev.auxcorretor.model.enums.StatusImovelEnum;
import com.nerdev.auxcorretor.model.enums.TipoImovelEnum;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
@EntityListeners(AuditingEntityListener.class)
@Table(
        indexes = {
                @Index(name = "idx_imovel_status", columnList = "statusImovel")
        }
)
public class Imovel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Embedded
    private Endereco endereco;

    @Column(nullable = false)
    private String titulo;

    @Column
    private String descricao;

    @Column(nullable = false)
    private BigDecimal valor;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FinalidadeImovelEnum finalidadeImovel;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoImovelEnum tipoImovel;


    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusImovelEnum statusImovel;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CompartilhamentoImovelEnum compartilhamentoImovel;

    @JoinColumn(name = "corretor_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Corretor corretorResponsavel;

    @Column
    private int quantidadeVisitas;

    @Column(nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime dataCadastro;

    @Column(nullable = false)
    @LastModifiedDate
    private LocalDateTime dataAtualizacao;

}
