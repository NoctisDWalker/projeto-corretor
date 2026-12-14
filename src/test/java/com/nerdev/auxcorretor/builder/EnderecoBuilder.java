package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Endereco;

public class EnderecoBuilder {

    public static Endereco.EnderecoBuilder enderecoValido() {
        return Endereco.builder()
                .logradouro("Logra01")
                .numero("10")
                .complemento("Endereço de Teste")
                .bairro("Centro")
                .cidade("Brasilia")
                .uf("DF")
                .cep("00000-00");
    }

}
