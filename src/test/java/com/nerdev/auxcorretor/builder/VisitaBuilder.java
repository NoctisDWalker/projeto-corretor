package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Atendimento;
import com.nerdev.auxcorretor.model.Imovel;
import com.nerdev.auxcorretor.model.Visita;
import com.nerdev.auxcorretor.model.enums.InteresseClienteEnum;
import com.nerdev.auxcorretor.model.enums.StatusVisitaEnum;

import java.time.LocalDateTime;
import java.util.UUID;

public class VisitaBuilder {

    public static Visita.VisitaBuilder novaVisitaValidaAgendada(Atendimento atendimento, Imovel imovel) {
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

    public static Visita.VisitaBuilder novaVisitaValidaRealizada(Atendimento atendimento, Imovel imovel) {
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

}
