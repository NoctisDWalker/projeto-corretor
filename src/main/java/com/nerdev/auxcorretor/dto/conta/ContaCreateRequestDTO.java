package com.nerdev.auxcorretor.dto.conta;

import com.nerdev.auxcorretor.model.enums.PlanoEnum;
import com.nerdev.auxcorretor.model.enums.StatusContaEnum;
import com.nerdev.auxcorretor.model.enums.TipoContaEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ContaCreateRequestDTO(
        @NotBlank(message = "O nome é obrigatório.")
        String nome,

        @NotNull(message = "O tipo da conta é obrigatório.")
        TipoContaEnum tipoConta,

        @NotBlank(message = "O documento é obrigatório.")
        String documento,

        @NotNull(message = "O plano é obrigatório.")
        PlanoEnum plano,

        @NotNull(message = "O status é obrigatório.")
        StatusContaEnum statusConta,

        @NotBlank(message = "O telefone é obrigatório.")
        String telefoneResponsavel,

        @NotBlank(message = "O email é obrigatório.")
        @Email
        String emailResponsavel
) {
}
