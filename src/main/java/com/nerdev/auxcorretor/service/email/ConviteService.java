package com.nerdev.auxcorretor.service.email;

import com.nerdev.auxcorretor.dto.email.ConviteRequestDTO;
import com.nerdev.auxcorretor.dto.email.ConviteResponseDTO;
import com.nerdev.auxcorretor.dto.email.ImobiliariaLinkDTO;
import com.nerdev.auxcorretor.mapper.ConviteMapper;
import com.nerdev.auxcorretor.model.Conta;
import com.nerdev.auxcorretor.model.Convite;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;
import com.nerdev.auxcorretor.repository.ConviteRepository;
import com.nerdev.auxcorretor.service.ServiceUtils;
import com.nerdev.auxcorretor.validation.ConviteValidator;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConviteService {

    private final ConviteRepository conviteRepository;
    private final ServiceUtils serviceUtils;
    private final EmailService emailService;
    private final ConviteMapper conviteMapper;
    private final ConviteValidator conviteValidator;

    @Transactional
    public ConviteResponseDTO criarConvite(ConviteRequestDTO conviteDto) {
        Conta contaLogada = getContaLogada();
        String emailDestino = conviteDto.email();

        conviteValidator.validaConvite(conviteDto, contaLogada.getId());

        Convite convite = criarConvite(contaLogada, conviteDto);
        conviteRepository.save(convite);

        String linkAceite = "http://localhost:8080/v1/convites/publico/" + convite.getToken();

        ImobiliariaLinkDTO imobiliaria = getImobiliaria(contaLogada);

        emailService.enviarEmailImobiliaria(imobiliaria, emailDestino, linkAceite);
        return conviteMapper.toResponseDto(convite);
    }

    private static @NonNull ImobiliariaLinkDTO getImobiliaria(Conta contaLogada) {
       return new ImobiliariaLinkDTO(
                contaLogada.getNome(),
                contaLogada.getDocumento(),
                contaLogada.getTelefoneResponsavel(),
                contaLogada.getEmailResponsavel()
        );
    }

    private Convite criarConvite(Conta conta, ConviteRequestDTO dto) {
        return Convite.builder()
                .conta(conta)
                .email(dto.email())
                .statusConvite(StatusConviteEnum.PENDENTE)
                .perfilUsuario(dto.perfilUsuario())
                .token(UUID.randomUUID().toString())
                .dataValidade(LocalDateTime.now().plusDays(2))
                .build();
    }

    private Conta getContaLogada() {
        return serviceUtils.obterContaLogado();
    }
}
