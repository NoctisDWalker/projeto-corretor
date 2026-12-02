package com.nerdev.auxcorretor.dto.email;

import com.nerdev.auxcorretor.dto.auth.UsuarioCredencialRequestDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorCreateRequestDTO;

public record AceitarConviteCadastroRequestDTO(
        CorretorCreateRequestDTO corretorCreateRequestDTO,
        UsuarioCredencialRequestDTO credencialRequestDTO
) {
}
