package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Cliente;
import com.nerdev.auxcorretor.model.Corretor;
import com.nerdev.auxcorretor.model.enums.StatusClienteEnum;

import java.util.UUID;


public class ClienteBuilder {


    // -- Novos Clientes --

    public static Cliente.ClienteBuilder novoClienteValido(Corretor corretor) {
        return Cliente.builder()
                .id(null)
                .corretor(corretor)
                .nome("Cliente 01")
                .telefone("00000000000")
                .email("email@gmail.com")
                .cpf("90354017004")
                .observacoes("Cliente para testes")
                .statusCliente(StatusClienteEnum.ATIVO);
    }

    public static Cliente.ClienteBuilder novoClienteValidoSemEmailECpf(Corretor corretor) {
        return Cliente.builder()
                .id(null)
                .corretor(corretor)
                .nome("Cliente 01")
                .telefone("00000000000")
                .email(null)
                .cpf(null)
                .observacoes("Cliente para testes")
                .statusCliente(StatusClienteEnum.ATIVO);
    }

    // -- Clientes Validos --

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

    public static Cliente.ClienteBuilder clienteValidoInativo() {
        return Cliente.builder()
                .id(UUID.randomUUID())
                .corretor(CorretorBuilder.corretorValidoSemDependencias().build())
                .nome("Cliente 01")
                .telefone("00000000000")
                .email("email@gmail.com")
                .cpf("90354017004")
                .observacoes("Cliente para testes")
                .statusCliente(StatusClienteEnum.INATIVO);
    }

    public static Cliente.ClienteBuilder clienteValidoAtivoComOutroTelefone() {
        return Cliente.builder()
                .id(UUID.randomUUID())
                .corretor(CorretorBuilder.corretorValidoSemDependencias().build())
                .nome("Cliente 01")
                .telefone("11111111111")
                .email("email@gmail.com")
                .cpf("90354017004")
                .observacoes("Cliente para testes")
                .statusCliente(StatusClienteEnum.ATIVO);
    }

    // -- Clientes invalidos --

    public static Cliente.ClienteBuilder novoClienteInvalidoSemNome(Corretor corretor) {
        return Cliente.builder()
                .id(null)
                .corretor(corretor)
                .nome("")
                .telefone("00000000000")
                .email("email@gmail.com")
                .cpf("90354017004")
                .observacoes("Cliente para testes")
                .statusCliente(StatusClienteEnum.ATIVO);
    }


}
