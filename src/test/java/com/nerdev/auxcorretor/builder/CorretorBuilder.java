package com.nerdev.auxcorretor.builder;

import com.nerdev.auxcorretor.model.Corretor;

import java.util.UUID;

public class CorretorBuilder {

    public static Corretor.CorretorBuilder corretorValidoSemDependencias(){
        return Corretor.builder()
                .id(UUID.randomUUID())
                .nome("Corretor 01")
                .cpf("94176984007")
                .bio("Corretor para testes.")
                .telefone("00000000000")
                .creci("12345-A")
                .ativo(true)
                .usuario(null)
                .corretorContas(null);
    }

}
