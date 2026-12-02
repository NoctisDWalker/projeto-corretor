package com.nerdev.auxcorretor.dto.email;

import com.nerdev.auxcorretor.dto.auth.UsuarioCredencialResponseDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorResponseDTO;

public record AceitarConviteCadastroResponseDTO(
        CorretorResponseDTO corretorResponseDTO,
        UsuarioCredencialResponseDTO credencialResponseDTO
) {

}
