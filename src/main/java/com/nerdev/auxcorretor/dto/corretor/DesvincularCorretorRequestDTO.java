package com.nerdev.auxcorretor.dto.corretor;

import com.nerdev.auxcorretor.model.enums.PlanoEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record DesvincularCorretorRequestDTO(
        @NotNull
        PlanoEnum plano,

        @NotNull
        String telefone,

        @NotNull
        @Email
        String email
) {
}
