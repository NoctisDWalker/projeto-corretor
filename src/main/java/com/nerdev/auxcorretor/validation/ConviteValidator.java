package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.dto.email.ConviteRequestDTO;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.model.Conta;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;
import com.nerdev.auxcorretor.repository.ConviteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ConviteValidator {

    private final ConviteRepository conviteRepository;

    public void validaConvite(ConviteRequestDTO conviteDto, UUID contaId) {
        validaDuplicidadeAtiva(conviteDto, contaId);
    }

    private void validaDuplicidadeAtiva(ConviteRequestDTO conviteDto, UUID contaId) {
        if (conviteDto == null) return;

        boolean existeConvite = conviteRepository.existsByContaIdEmailAndStatusConvite(
                contaId,
                conviteDto.email(),
                StatusConviteEnum.PENDENTE);


        if (existeConvite) {
            throw new BusinessException("Já existe um convite pendente para este e-mail.");
        }

    }

}
