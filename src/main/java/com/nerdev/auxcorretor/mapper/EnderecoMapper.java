package com.nerdev.auxcorretor.mapper;

import com.nerdev.auxcorretor.dto.imobiliaria.endereco.EnderecoCreateRequestDTO;
import com.nerdev.auxcorretor.dto.imobiliaria.endereco.EnderecoResponseDTO;
import com.nerdev.auxcorretor.model.Endereco;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EnderecoMapper {
    Endereco toEntity(EnderecoCreateRequestDTO dto);

    EnderecoResponseDTO toResponseDTO(Endereco entity);
}
