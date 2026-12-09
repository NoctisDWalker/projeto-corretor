package com.nerdev.auxcorretor.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Testes do Status do Atendimento")
class StatusAtendimentoEnumTest {
    /**
     * Testes unitários em {@link StatusAtendimentoEnum}
     */

    @ParameterizedTest
    @EnumSource(
            value = StatusAtendimentoEnum.class,
            names = {"VENDA_CONCLUIDA", "PERDIDO", "INATIVO"}
    )
    @DisplayName("Deve retornar verdadeiro os status finais")
    void deveMarcarComoFinalizado(StatusAtendimentoEnum statusAtendimento) {
        boolean status = statusAtendimento.isFinalizado();
        assertThat(status).isTrue();
    }

    @ParameterizedTest
    @EnumSource(
            value = StatusAtendimentoEnum.class,
            names = {"NOVO_LEAD", "PRIMEIRO_CONTATO", "EM_ATENDIMENTO", "VISITA_AGENDADA", "VISITA_REALIZADA", "PROPOSTA_ENVIADA", "NEGOCIANDO"}
    )
    @DisplayName("Deve retornar falso os status não finais")
    void naoDeveMarcarComoFinalizado(StatusAtendimentoEnum statusAtendimento) {
        boolean status = statusAtendimento.isFinalizado();
        assertThat(status).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            // Avanço Linear do Funil de Vendas
            "NOVO_LEAD, PRIMEIRO_CONTATO",
            "PRIMEIRO_CONTATO, EM_ATENDIMENTO",
            "EM_ATENDIMENTO, VISITA_AGENDADA",
            "VISITA_AGENDADA, VISITA_REALIZADA",
            "VISITA_REALIZADA, PROPOSTA_ENVIADA",
            "PROPOSTA_ENVIADA, NEGOCIANDO",
            "NEGOCIANDO, VENDA_CONCLUIDA",

            // Saídas para PERDIDO a partir de qualquer etapa ativa
            "NOVO_LEAD, PERDIDO",
            "PRIMEIRO_CONTATO, PERDIDO",
            "EM_ATENDIMENTO, PERDIDO",
            "VISITA_AGENDADA, PERDIDO",
            "VISITA_REALIZADA, PERDIDO",
            "PROPOSTA_ENVIADA, PERDIDO",
            "NEGOCIANDO, PERDIDO",

            // Saídas para INATIVO a partir de qualquer etapa ativa
            "NOVO_LEAD, INATIVO",
            "PRIMEIRO_CONTATO, INATIVO",
            "EM_ATENDIMENTO, INATIVO",
            "VISITA_AGENDADA, INATIVO",
            "VISITA_REALIZADA, INATIVO",
            "PROPOSTA_ENVIADA, INATIVO",
            "NEGOCIANDO, INATIVO"
    })
    @DisplayName("Deve permitir transição da máquina de estados para status válidos")
    void devePermitirTransacoesValidas(StatusAtendimentoEnum origem, StatusAtendimentoEnum destino) {
        boolean status = origem.podeTransicionarPara(destino);
        assertThat(status).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            // Pulos proibidos (ex: ir de Lead direto para Venda ou Proposta)
            "NOVO_LEAD, PROPOSTA_ENVIADA",
            "NOVO_LEAD, VENDA_CONCLUIDA",
            "EM_ATENDIMENTO, VENDA_CONCLUIDA",

            // Retrocessos proibidos (ex: tentar voltar o funil)
            "PRIMEIRO_CONTATO, NOVO_LEAD",
            "EM_ATENDIMENTO, PRIMEIRO_CONTATO",
            "VISITA_REALIZADA, VISITA_AGENDADA",
            "NEGOCIANDO, PROPOSTA_ENVIADA",

            // Tentativas saindo de Estados Finais (Nenhuma transição é permitida)
            "VENDA_CONCLUIDA, NOVO_LEAD",
            "PERDIDO, EM_ATENDIMENTO",
            "INATIVO, PRIMEIRO_CONTATO"
    })
    @DisplayName("Deve impedir transição da máquina de estados para status inválidos")
    void deveImpedirTransacoesInvalidas(StatusAtendimentoEnum origem, StatusAtendimentoEnum destino) {
        boolean status = origem.podeTransicionarPara(destino);
        assertThat(status).isFalse();
    }

}