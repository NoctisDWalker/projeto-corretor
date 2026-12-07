package com.nerdev.auxcorretor.controller;

import com.nerdev.auxcorretor.controller.docs.ConvitesDoc;
import com.nerdev.auxcorretor.dto.email.AceitarConviteCadastroRequestDTO;
import com.nerdev.auxcorretor.dto.email.AceitarConviteCadastroResponseDTO;
import com.nerdev.auxcorretor.dto.email.ConviteRequestDTO;
import com.nerdev.auxcorretor.dto.email.ConviteResponseDTO;
import com.nerdev.auxcorretor.service.email.ConviteService;
import com.nerdev.auxcorretor.web.util.RestLocationBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/convites")
public class ConviteController implements ConvitesDoc {

    private final ConviteService conviteService;
    private final RestLocationBuilder restLocationBuilder;

    @Override
    @PostMapping("/criar-convite")
    public ResponseEntity<ConviteResponseDTO> criarConvite(
            @Valid @RequestBody ConviteRequestDTO conviteRequestDTO
    ) {
        ConviteResponseDTO conviteResponse = conviteService.criarConvite(conviteRequestDTO);
        URI location = restLocationBuilder.build(conviteResponse.id());
        return ResponseEntity.created(location).body(conviteResponse);
    }

    @Override
    @PostMapping("/aceitar/novo-usuario/{token}")
    public ResponseEntity<AceitarConviteCadastroResponseDTO> aceitarConviteNovoUsuario(
            @Valid @RequestBody AceitarConviteCadastroRequestDTO requestDTO,
            @PathVariable String token) {

        AceitarConviteCadastroResponseDTO responeDto = conviteService.aceitarConviteNovoUsuario(requestDTO, token);
        URI location = restLocationBuilder.build(responeDto.credencialResponseDTO().id());
        return ResponseEntity.created(location).body(responeDto);
    }

    @Override
    @PostMapping("/aceitar/corretor-logado/{token}")
    public ResponseEntity<Void> aceitarConvitePorCorretorLogado(
            @PathVariable String token) {

        conviteService.aceitarConviteCorretorLogado(token);
        return ResponseEntity.noContent().build();
    }

}
