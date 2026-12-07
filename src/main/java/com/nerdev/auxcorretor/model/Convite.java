package com.nerdev.auxcorretor.model;

import com.nerdev.auxcorretor.model.enums.PerfilUsuarioEnum;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "convite")
@Getter
@Setter
@Builder
@ToString(exclude = "conta")
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Convite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Conta conta;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusConviteEnum statusConvite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PerfilUsuarioEnum perfilUsuario;

    @Column(nullable = false)
    private String token;

    @Column(nullable = false)
    private LocalDateTime dataValidade;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime createdAt;

}
