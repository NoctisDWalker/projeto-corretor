package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Cliente;
import com.nerdev.auxcorretor.model.enums.StatusClienteEnum;

import java.util.UUID;


public class ClienteBuilder {

    public static Cliente.ClienteBuilder clienteValidoAtivo() {
        return Cliente.builder()
                .id(UUID.randomUUID())
                .corretor(CorretorBuilder.corretorValidoSemDependencias().build())
                .nome("Cliente 01")
                .telefone("00000000000")
                .email("email@gmail.com")
                .cpf("90354017004")
                .observacoes("Cliente para testes")
                .statusCliente(StatusClienteEnum.ATIVO);
    }

}
