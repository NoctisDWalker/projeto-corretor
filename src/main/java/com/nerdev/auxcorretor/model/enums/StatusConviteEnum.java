package com.nerdev.auxcorretor.model.enums;

import java.util.Set;

public enum StatusConviteEnum {

    PENDENTE,
    ACEITO,
    RECUSADO,
    EXPIRADO;

    private Set<StatusConviteEnum> proximosStatus;

    static {
        PENDENTE.proximosStatus = Set.of(ACEITO, RECUSADO, EXPIRADO);
        ACEITO.proximosStatus = Set.of();
        RECUSADO.proximosStatus = Set.of();
        EXPIRADO.proximosStatus = Set.of();
    }

    public boolean podeTransicionarPara(StatusConviteEnum destino) {
        return proximosStatus != null && proximosStatus.contains(destino);
    }
}
