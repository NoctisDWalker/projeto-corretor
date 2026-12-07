package com.nerdev.auxcorretor.dto.conta;

import com.nerdev.auxcorretor.model.enums.PlanoEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ContaCadastroInicialRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String nome,

        @NotBlank(message = "O documento é obrigatório.")
        String documento,

        @NotBlank(message = "O e-mail do responsável é obrigatório.")
        String emailResponsavel,

        @NotBlank(message = "O telefone do responsável é obrigatório.")
        String telefoneResponsavel,

        @NotNull(message = "O plano é obrigatório.")
        PlanoEnum plano
) {



}
