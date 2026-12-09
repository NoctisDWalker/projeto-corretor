package com.nerdev.auxcorretor.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Testes do Status da Conta")
class StatusContaEnumTest {
    /**
     * Testes unitários em {@link StatusContaEnum}
     */

    @ParameterizedTest
    @EnumSource(
            value = StatusContaEnum.class,
            names = {"SUSPENSA", "CANCELADA"}
    )
    @DisplayName("Deve marcar como acesso bloqueado")
    void deveMarcarComoAcessoBloqueado(StatusContaEnum statusConta) {
        boolean acessoBloqueado = statusConta.acessoBloqueado();
        assertThat(acessoBloqueado).isTrue();
    }

    @ParameterizedTest
    @EnumSource(
            value = StatusContaEnum.class,
            names = {"TRIAL", "ATIVA"}
    )
    @DisplayName("Não deve marcar como acesso bloqueado")
    void naoDeveMarcarComoAcessoBloqueado(StatusContaEnum statusConta) {
        boolean acessoBloqueado = statusConta.acessoBloqueado();
        assertThat(acessoBloqueado).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "TRIAL, ATIVA",
            "TRIAL, SUSPENSA",
            "ATIVA, SUSPENSA",
            "ATIVA, CANCELADA",
            "SUSPENSA, ATIVA",
            "SUSPENSA, CANCELADA",
            "CANCELADA, ATIVA"
    })
    @DisplayName("Deve permitir transações válidas")
    void devePermitirTransacoesValidas(StatusContaEnum origem, StatusContaEnum destino) {
        boolean podeTracisionar = origem.podeTransicionarPara(destino);
        assertThat(podeTracisionar).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "TRIAL, CANCELADA",
            "ATIVA, TRIAL",
            "SUSPENSA, TRIAL",
            "CANCELADA, TRIAL",
            "CANCELADA, SUSPENSA"
    })
    @DisplayName("Deve impedir transações inválidas")
    void deveImpedirTransacoesInvalidas(StatusContaEnum origem, StatusContaEnum destino) {
        boolean podeTracisionar = origem.podeTransicionarPara(destino);
        assertThat(podeTracisionar).isFalse();
    }
}