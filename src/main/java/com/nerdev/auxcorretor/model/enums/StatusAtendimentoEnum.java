package com.nerdev.auxcorretor.model.enums;

import java.util.List;
import java.util.Set;

public enum StatusAtendimentoEnum {

    NOVO_LEAD(false),
    PRIMEIRO_CONTATO(false),
    EM_ATENDIMENTO(false),
    VISITA_AGENDADA(false),
    VISITA_REALIZADA(false),
    PROPOSTA_ENVIADA(false),
    NEGOCIANDO(false),

    VENDA_CONCLUIDA(true),
    PERDIDO(true),
    INATIVO(true);

    private final boolean finalizado;
    private Set<StatusAtendimentoEnum> proximosStatus;


    StatusAtendimentoEnum(boolean finalizado) {
        this.finalizado = finalizado;
    }

    static {
        NOVO_LEAD.proximosStatus = Set.of(PRIMEIRO_CONTATO, PERDIDO, INATIVO);
        PRIMEIRO_CONTATO.proximosStatus = Set.of(EM_ATENDIMENTO, PERDIDO, INATIVO);
        EM_ATENDIMENTO.proximosStatus = Set.of(VISITA_AGENDADA, PERDIDO, INATIVO);
        VISITA_AGENDADA.proximosStatus = Set.of(VISITA_REALIZADA, PERDIDO, INATIVO);
        VISITA_REALIZADA.proximosStatus = Set.of(PROPOSTA_ENVIADA, PERDIDO, INATIVO);
        PROPOSTA_ENVIADA.proximosStatus = Set.of(NEGOCIANDO, PERDIDO, INATIVO);
        NEGOCIANDO.proximosStatus = Set.of(VENDA_CONCLUIDA, PERDIDO, INATIVO);

        VENDA_CONCLUIDA.proximosStatus = Set.of();
        PERDIDO.proximosStatus = Set.of();
        INATIVO.proximosStatus = Set.of();
    }

    public boolean isFinalizado() {
        return finalizado;
    }

    public boolean isAtivo() {
        return !finalizado;
    }

    public static List<StatusAtendimentoEnum> statusFinais() {
        return List.of(VENDA_CONCLUIDA, PERDIDO, INATIVO);
    }

    public boolean podeTransicionarPara(StatusAtendimentoEnum destino) {
        return proximosStatus != null && proximosStatus.contains(destino);
    }

}
