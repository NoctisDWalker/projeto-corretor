package com.nerdev.auxcorretor.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Testes do status de Convite")
class StatusConviteEnumTest {
    /**
     * Testes unitários em {@link StatusConviteEnum}
     */

    @ParameterizedTest
    @CsvSource({
        "PENDENTE, ACEITO",
        "PENDENTE, RECUSADO",
        "PENDENTE, EXPIRADO"
    })
    @DisplayName("Deve permitir transações válidas")
    void devePermitirTransacoesValidas(StatusConviteEnum origem, StatusConviteEnum destino) {
        boolean status = origem.podeTransicionarPara(destino);
        assertThat(status).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
        "ACEITO, PENDENTE",
        "ACEITO, RECUSADO",
        "ACEITO, EXPIRADO",

        "RECUSADO, PENDENTE",
        "RECUSADO, ACEITO",
        "RECUSADO, EXPIRADO",

        "EXPIRADO, PENDENTE",
        "EXPIRADO, ACEITO",
        "EXPIRADO, RECUSADO",
    })
    @DisplayName("Deve permitir transações válidas")
    void deveImpedirTransacoesInvalidas(StatusConviteEnum origem, StatusConviteEnum destino) {
        boolean status = origem.podeTransicionarPara(destino);
        assertThat(status).isFalse();
    }

}