package com.nerdev.auxcorretor.dto.email;

import com.nerdev.auxcorretor.model.enums.PerfilUsuarioEnum;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;

import java.time.LocalDateTime;
import java.util.UUID;

public record ConviteResponseDTO(
        UUID id,
        String email,
        StatusConviteEnum statusConvite,
        PerfilUsuarioEnum perfilUsuario,
        LocalDateTime dataValidade,
        String token
) {
}
