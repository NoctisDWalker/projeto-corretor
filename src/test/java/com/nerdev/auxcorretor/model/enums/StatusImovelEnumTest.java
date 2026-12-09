package com.nerdev.auxcorretor.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Testes do status de Imovel")
class StatusImovelEnumTest {
    /**
     * Testes unitários em {@link StatusImovelEnum}
     */


    @ParameterizedTest
    @EnumSource(
            value = StatusImovelEnum.class,
            names = {"VENDIDO", "ALUGADO", "INATIVO"}
    )
    @DisplayName("Deve retornar verdadeiro quando o status for final")
    void deveMarcarComoFinalizado(StatusImovelEnum statusImovel) {
        boolean status = statusImovel.isFinalizado();
        assertThat(status).isTrue();
    }

    @ParameterizedTest
    @EnumSource(
            value = StatusImovelEnum.class,
            names = {"DISPONIVEL", "RESERVADO"}
    )
    @DisplayName("Não deve retornar verdadeiro quando o status não for final")
    void naoDeveMarcarComoFinalizado(StatusImovelEnum statusImovel) {
        boolean status = statusImovel.isFinalizado();
        assertThat(status).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            // A partir de DISPONIVEL
            "DISPONIVEL, RESERVADO",
            "DISPONIVEL, VENDIDO",
            "DISPONIVEL, ALUGADO",
            "DISPONIVEL, INATIVO",

            // A partir de RESERVADO (Fluxo de avanço ou desistência)
            "RESERVADO, DISPONIVEL",
            "RESERVADO, VENDIDO",
            "RESERVADO, ALUGADO",

            // Casos de Distrato (VENDIDO/ALUGADO voltam ao mercado)
            "VENDIDO, DISPONIVEL",
            "VENDIDO, RESERVADO",
            "ALUGADO, DISPONIVEL",
            "ALUGADO, RESERVADO",

            // Reativação de Imóvel
            "INATIVO, DISPONIVEL"
    })
    @DisplayName("Deve permitir transações válidas entre status")
    void devePermitirTransacoesValiadas(StatusImovelEnum origem, StatusImovelEnum destino) {
        boolean status = origem.podeTransicionarPara(destino);
        assertThat(status).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            // Bloqueios diretos a partir de VENDIDO (Precisa voltar para DISPONIVEL antes)
            "VENDIDO, ALUGADO",
            "VENDIDO, INATIVO",

            // Bloqueios diretos a partir de ALUGADO
            "ALUGADO, VENDIDO",
            "ALUGADO, INATIVO",

            // Bloqueios diretos a partir de RESERVADO
            "RESERVADO, INATIVO",

            // Bloqueios a partir de INATIVO (Não pode ir direto para finalizados ou reservados)
            "INATIVO, RESERVADO",
            "INATIVO, VENDIDO",
            "INATIVO, ALUGADO"
    })
    @DisplayName("Deve impedir transações inválidas entre status")
    void naodevePermitirTransacoesValiadas(StatusImovelEnum origem, StatusImovelEnum destino) {
        boolean status = origem.podeTransicionarPara(destino);
        assertThat(status).isFalse();
    }
}