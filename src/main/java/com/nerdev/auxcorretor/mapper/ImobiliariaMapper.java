package com.nerdev.auxcorretor.mapper;

import com.nerdev.auxcorretor.dto.imobiliaria.ImobiliariaResponseDTO;
import com.nerdev.auxcorretor.dto.imobiliaria.endereco.EnderecoResponseDTO;
import com.nerdev.auxcorretor.model.Imobiliaria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImobiliariaMapper {

    private final EnderecoMapper enderecoMapper;

    public ImobiliariaResponseDTO toResponse (Imobiliaria imobiliaria) {
        if (imobiliaria == null) return null;

        EnderecoResponseDTO enderecoDto = enderecoMapper.toResponseDTO(imobiliaria.getEndereco());

        return new ImobiliariaResponseDTO(
                imobiliaria.getId(),
                imobiliaria.getNomeFantasia(),
                imobiliaria.getBio(),
                imobiliaria.getFotoUrl(),
                enderecoDto
        );

    }

}
