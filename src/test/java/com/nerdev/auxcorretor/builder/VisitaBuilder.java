package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Atendimento;
import com.nerdev.auxcorretor.model.Imovel;
import com.nerdev.auxcorretor.model.Visita;
import com.nerdev.auxcorretor.model.enums.InteresseClienteEnum;
import com.nerdev.auxcorretor.model.enums.StatusVisitaEnum;

import java.time.LocalDateTime;
import java.util.UUID;

public class VisitaBuilder {

    // -- Novas Visitas --
    public static Visita.VisitaBuilder novaVisitaValida(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(null)
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().plusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.AGENDADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }



    // -- Visitas Válidas --

    public static Visita.VisitaBuilder visitaValidaAgendada(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(UUID.randomUUID())
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().plusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.AGENDADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder visitaValidaConfirmada(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(UUID.randomUUID())
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().plusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.CONFIRMADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder visitaValidaCancelada(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(UUID.randomUUID())
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().plusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.CANCELADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder visitaValidaRealizada(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(UUID.randomUUID())
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().minusDays(1))
                .dataHoraRealizada(LocalDateTime.now())
                .statusVisita(StatusVisitaEnum.REALIZADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Realizada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder visitaValidaAtualizadaInteresseClienteAlto(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(UUID.randomUUID())
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().plusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.AGENDADA)
                .interesseCliente(InteresseClienteEnum.ALTO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    // -- Visitas inválidas --

    public static Visita.VisitaBuilder novaVisitaInvalidaComDataAgendadaNoPassado(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(null)
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().minusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.AGENDADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder novaVisitaInvalidaDataHoraAgendadaNull(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(null)
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(null)
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.AGENDADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder novaVisitaInvalidaStatusRealizada(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(null)
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().plusDays(1))
                .dataHoraRealizada(LocalDateTime.now().plusDays(1))
                .statusVisita(StatusVisitaEnum.REALIZADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Agendada")
                .historicos(null);
    }

    public static Visita.VisitaBuilder visitaInvalidaFinalizadaSemDataRealizada(Atendimento atendimento, Imovel imovel) {
        return Visita.builder()
                .id(UUID.randomUUID())
                .atendimento(atendimento)
                .imovel(imovel)
                .dataHoraAgendada(LocalDateTime.now().minusDays(1))
                .dataHoraRealizada(null)
                .statusVisita(StatusVisitaEnum.REALIZADA)
                .interesseCliente(InteresseClienteEnum.MEDIO)
                .observacoes("Visita de Teste Realizada")
                .historicos(null);
    }

}
