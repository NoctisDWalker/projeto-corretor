package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Corretor;
import com.nerdev.auxcorretor.model.Imovel;
import com.nerdev.auxcorretor.model.enums.CompartilhamentoImovelEnum;
import com.nerdev.auxcorretor.model.enums.FinalidadeImovelEnum;
import com.nerdev.auxcorretor.model.enums.StatusImovelEnum;
import com.nerdev.auxcorretor.model.enums.TipoImovelEnum;

import java.math.BigDecimal;
import java.util.UUID;

public class ImovelBuilder {

    public static Imovel.ImovelBuilder imovelValido(Corretor corretor) {
        return Imovel.builder()
                .id(UUID.randomUUID())
                .titulo("Imovel para testes")
                .descricao("Imovel de teste")
                .valor(new BigDecimal(350000))
                .finalidadeImovel(FinalidadeImovelEnum.VENDA)
                .tipoImovel(TipoImovelEnum.CASA)
                .endereco(EnderecoBuilder.enderecoValido().build())
                .statusImovel(StatusImovelEnum.DISPONIVEL)
                .compartilhamentoImovel(CompartilhamentoImovelEnum.PRIVADO)
                .corretorResponsavel(corretor);
    }

    public static Imovel.ImovelBuilder imovelValidoVendido(Corretor corretor) {
        return Imovel.builder()
                .id(UUID.randomUUID())
                .titulo("Imovel para testes")
                .descricao("Imovel de teste")
                .valor(new BigDecimal(350000))
                .finalidadeImovel(FinalidadeImovelEnum.VENDA)
                .tipoImovel(TipoImovelEnum.CASA)
                .endereco(EnderecoBuilder.enderecoValido().build())
                .statusImovel(StatusImovelEnum.VENDIDO)
                .compartilhamentoImovel(CompartilhamentoImovelEnum.PRIVADO)
                .corretorResponsavel(corretor);
    }

    public static Imovel.ImovelBuilder imovelValidoInativo(Corretor corretor) {
        return Imovel.builder()
                .id(UUID.randomUUID())
                .titulo("Imovel para testes vendido")
                .descricao("Imovel de teste vendido")
                .valor(new BigDecimal(400000))
                .finalidadeImovel(FinalidadeImovelEnum.VENDA)
                .tipoImovel(TipoImovelEnum.CASA)
                .endereco(EnderecoBuilder.enderecoValido().build())
                .statusImovel(StatusImovelEnum.INATIVO)
                .compartilhamentoImovel(CompartilhamentoImovelEnum.PRIVADO)
                .corretorResponsavel(corretor);
    }

}
