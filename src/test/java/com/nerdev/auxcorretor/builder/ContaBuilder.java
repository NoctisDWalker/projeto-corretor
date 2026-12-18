package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Conta;
import com.nerdev.auxcorretor.model.Usuario;
import com.nerdev.auxcorretor.model.enums.PlanoEnum;
import com.nerdev.auxcorretor.model.enums.StatusContaEnum;
import com.nerdev.auxcorretor.model.enums.TipoContaEnum;

import java.time.LocalDateTime;
import java.util.UUID;

public class ContaBuilder {

    // -- Novas Contas --

    public static Conta.ContaBuilder novaContaIndividualValidaSemDependencias() {
        return Conta.builder()
                .id(null)
                .nome("Nova Conta Teste")
                .tipoConta(TipoContaEnum.INDIVIDUAL)
                .statusConta(StatusContaEnum.ATIVA)
                .documento("00000000000")
                .emailResponsavel("email@gmail.com")
                .telefoneResponsavel("00000000000")
                .dataExpiracao(LocalDateTime.now().plusDays(90))
                .plano(PlanoEnum.CORRETOR_INDIVIDUAL_PLUS);
    }

    // -- Contas Válidas --

    public static Conta.ContaBuilder contaIndividualValidaSemDependencias() {
        return Conta.builder()
                .id(UUID.randomUUID())
                .nome("Conta Teste Individual")
                .tipoConta(TipoContaEnum.INDIVIDUAL)
                .statusConta(StatusContaEnum.ATIVA)
                .documento("11111111111")
                .emailResponsavel("email@gmail.com")
                .telefoneResponsavel("11111111111")
                .dataExpiracao(LocalDateTime.now().plusDays(90))
                .plano(PlanoEnum.CORRETOR_INDIVIDUAL_PLUS);
    }

    public static Conta.ContaBuilder contaIndividualTrialValidaSemDependencias() {
        return Conta.builder()
                .id(UUID.randomUUID())
                .nome("Conta Teste Individual")
                .tipoConta(TipoContaEnum.INDIVIDUAL)
                .statusConta(StatusContaEnum.TRIAL)
                .documento("11111111111")
                .emailResponsavel("email@gmail.com")
                .telefoneResponsavel("11111111111")
                .dataExpiracao(LocalDateTime.now().plusDays(90))
                .plano(PlanoEnum.CORRETOR_INDIVIDUAL_PLUS);
    }

    public static Conta.ContaBuilder contaIndividualValidaCancelada() {
        return Conta.builder()
                .id(UUID.randomUUID())
                .nome("Conta Teste Individual")
                .tipoConta(TipoContaEnum.INDIVIDUAL)
                .statusConta(StatusContaEnum.CANCELADA)
                .documento("11111111111")
                .emailResponsavel("email@gmail.com")
                .telefoneResponsavel("11111111111")
                .dataExpiracao(LocalDateTime.now().plusDays(90))
                .plano(PlanoEnum.CORRETOR_INDIVIDUAL_PLUS);
    }

    public static Conta.ContaBuilder contaIndividualValidaExpirada () {
        return Conta.builder()
                .id(UUID.randomUUID())
                .nome("Conta Teste Individual")
                .tipoConta(TipoContaEnum.INDIVIDUAL)
                .statusConta(StatusContaEnum.ATIVA)
                .documento("11111111111")
                .emailResponsavel("email@gmail.com")
                .telefoneResponsavel("11111111111")
                .dataExpiracao(LocalDateTime.now().minusDays(30))
                .plano(PlanoEnum.CORRETOR_INDIVIDUAL_PLUS);
    }


}
