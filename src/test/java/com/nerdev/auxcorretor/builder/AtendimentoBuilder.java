package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Atendimento;
import com.nerdev.auxcorretor.model.enums.StatusAtendimentoEnum;

import java.time.LocalDateTime;
import java.util.UUID;

public class AtendimentoBuilder {

    public static Atendimento.AtendimentoBuilder atendimentoValidoEmAbertoSemVisitas() {
        return Atendimento.builder()
                .id(UUID.randomUUID())
                .corretor(CorretorBuilder.corretorValidoSemDependencias().build())
                .cliente(ClienteBuilder.clienteValidoAtivo().build())
                .statusAtendimento(StatusAtendimentoEnum.NOVO_LEAD)
                .observacoes("Atendimento de Teste")
                .visitas(null);
    }

    public static Atendimento.AtendimentoBuilder atendimentoValidoFinalizadoSemVisitas() {
        return Atendimento.builder()
                .id(UUID.randomUUID())
                .corretor(CorretorBuilder.corretorValidoSemDependencias().build())
                .cliente(ClienteBuilder.clienteValidoAtivo().build())
                .statusAtendimento(StatusAtendimentoEnum.VENDA_CONCLUIDA)
                .observacoes("Atendimento de Teste finalizado")
                .dataCadastro(LocalDateTime.now().minusDays(2))
                .dataFim(LocalDateTime.now().minusDays(1));
    }

}
