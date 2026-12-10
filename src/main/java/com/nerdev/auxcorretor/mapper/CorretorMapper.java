package com.nerdev.auxcorretor.mapper;

import com.nerdev.auxcorretor.dto.corretor.CorretorFindResponseDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorResponseDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorResumoDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorUpdateRequestDTO;
import com.nerdev.auxcorretor.model.Corretor;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CorretorMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Corretor entity, CorretorUpdateRequestDTO dto);

    CorretorResponseDTO toResponseDTO(Corretor entity);

    List<CorretorResponseDTO> toDtoList(List<Corretor> entities);

    CorretorFindResponseDTO toFindDto(Corretor corretor);

    CorretorResumoDTO toResumoDTO(Corretor entity);
}
