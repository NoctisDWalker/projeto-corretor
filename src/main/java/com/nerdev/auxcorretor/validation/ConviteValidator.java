package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.dto.email.AceitarConviteCadastroRequestDTO;
import com.nerdev.auxcorretor.dto.email.ConviteRequestDTO;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.exception.NotFoundException;
import com.nerdev.auxcorretor.model.Convite;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;
import com.nerdev.auxcorretor.repository.ConviteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ConviteValidator {

    private final ConviteRepository conviteRepository;

    public void validaConvite(ConviteRequestDTO conviteDto, UUID contaId) {
        validaDuplicidadeAtiva(conviteDto, contaId);
    }

    public Convite validaTokenEObterConvite(String token) {
        Convite convite = conviteRepository.findByToken(token)
                .orElseThrow(() -> new NotFoundException("Convite não encontrado"));


        validaStatusConvitePendente(convite);
        validaConviteExpiracao(convite);

        return convite;
    }

    private void validaConviteExpiracao(Convite convite) {
        LocalDateTime dataHoraValidade = convite.getDataValidade();
        LocalDateTime dataHoraAtual = LocalDateTime.now();

        if (dataHoraValidade.isBefore(dataHoraAtual)) {
            convite.setStatusConvite(StatusConviteEnum.EXPIRADO);
            conviteRepository.save(convite);
            throw new BusinessException("Convite Expirado : " + convite.getDataValidade().toString());
        }
    }

    private void validaStatusConvitePendente(Convite convite) {
        if (convite == null) return;

        if (convite.getStatusConvite() != StatusConviteEnum.PENDENTE) {
            throw new BusinessException("Status de convite invalido para aceite");
        }
    }

    private void validaDuplicidadeAtiva(ConviteRequestDTO conviteDto, UUID contaId) {
        if (conviteDto == null) return;

        boolean existeConvite = conviteRepository.existsByContaIdAndEmailAndStatusConvite(
                contaId,
                conviteDto.email(),
                StatusConviteEnum.PENDENTE);


        if (existeConvite) {
            throw new BusinessException("Já existe um convite pendente para este e-mail.");
        }

    }

}
