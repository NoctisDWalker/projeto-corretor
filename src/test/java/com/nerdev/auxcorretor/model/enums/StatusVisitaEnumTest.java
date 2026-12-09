package com.nerdev.auxcorretor.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Testes do Status de Visita")
class StatusVisitaEnumTest {
    /**
     * Testes unitários em {@link StatusVisitaEnum}
     */


    @ParameterizedTest
    @EnumSource(
            value = StatusVisitaEnum.class,
            names = {"REALIZADA", "CANCELADA", "NAO_COMPARECEU"}
    )
    @DisplayName("Deve marcar status como finalizado quando for um status final")
    void deveMarcarComoFinalizadoQuandoForUmStatusFinal(StatusVisitaEnum statusVisita) {
        boolean status = statusVisita.isFinalizado();
        assertThat(status).isTrue();
    }


    @ParameterizedTest
    @EnumSource(
            value = StatusVisitaEnum.class,
            names = {"AGENDADA", "CONFIRMADA", "REMARCADA"}
    )
    @DisplayName("Deve marcar status como não finalizado quando for um status ativo")
    void deveMarcarComoAtivoQuandoNaoForUmStatusFinal(StatusVisitaEnum statusVisita) {
        boolean status = statusVisita.isFinalizado();
        assertThat(status).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "AGENDADA, CONFIRMADA",
            "AGENDADA, CANCELADA",
            "CONFIRMADA, REMARCADA",
            "CONFIRMADA, REALIZADA",
            "CONFIRMADA, CANCELADA",
            "CONFIRMADA, NAO_COMPARECEU",
            "REMARCADA, CONFIRMADA",
            "REMARCADA, REALIZADA",
            "REMARCADA, CANCELADA",
            "REMARCADA, NAO_COMPARECEU",
            "CANCELADA, REMARCADA",

    })
    @DisplayName("Deve permitir transições válidas na jornada da visita")
    void devePermitirTransacoesValidas(StatusVisitaEnum origem, StatusVisitaEnum destino) {
        boolean podeTransisionar = origem.podeTransicionarPara(destino);
        assertThat(podeTransisionar).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "AGENDADA, REALIZADA",
            "CONFIRMADA, AGENDADA",
            "REMARCADA, AGENDADA",
            "REALIZADA, CONFIRMADA",
            "CANCELADA, CONFIRMADA",
            "NAO_COMPARECEU, AGENDADA",
    })
    @DisplayName("Deve impedir transições inválidas na jornada da visita")
    void deveImpedirTransacoesInvalidas(StatusVisitaEnum origem, StatusVisitaEnum destino) {
        boolean podeTransicionar = origem.podeTransicionarPara(destino);
        assertThat(podeTransicionar).isFalse();
    }
}