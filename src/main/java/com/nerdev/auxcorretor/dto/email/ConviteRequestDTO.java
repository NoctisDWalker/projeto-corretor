package com.nerdev.auxcorretor.dto.email;

import com.nerdev.auxcorretor.model.enums.PerfilUsuarioEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConviteRequestDTO(

        @Email
        @NotBlank
        String email,

        @NotNull
        PerfilUsuarioEnum perfilUsuario
) {
}
