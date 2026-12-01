package com.nerdev.auxcorretor.mapper;

import com.nerdev.auxcorretor.dto.email.ConviteResponseDTO;
import com.nerdev.auxcorretor.model.Convite;
import org.springframework.stereotype.Component;

@Component
public class ConviteMapper {

    public ConviteResponseDTO toResponseDto(Convite convite) {

        if (convite == null) return null;

        return new ConviteResponseDTO(
                convite.getId(),
                convite.getEmail(),
                convite.getStatusConvite(),
                convite.getPerfilUsuario(),
                convite.getDataValidade(),
                convite.getToken()
        );
    }

}
