package com.nerdev.auxcorretor.service.email;

import com.nerdev.auxcorretor.dto.auth.UsuarioCredencialResponseDTO;
import com.nerdev.auxcorretor.dto.email.*;
import com.nerdev.auxcorretor.exception.NotFoundException;
import com.nerdev.auxcorretor.mapper.ConviteMapper;
import com.nerdev.auxcorretor.model.*;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;
import com.nerdev.auxcorretor.repository.ConviteRepository;
import com.nerdev.auxcorretor.repository.CorretorContaRepository;
import com.nerdev.auxcorretor.repository.UsuarioRepository;
import com.nerdev.auxcorretor.service.AuthService;
import com.nerdev.auxcorretor.service.ServiceUtils;
import com.nerdev.auxcorretor.validation.ConviteValidator;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConviteService {

    private final ConviteRepository conviteRepository;
    private final CorretorContaRepository corretorContaRepository;
    private final ServiceUtils serviceUtils;
    private final EmailService emailService;
    private final ConviteMapper conviteMapper;
    private final AuthService authService;
    private final ConviteValidator conviteValidator;
    private final UsuarioRepository usuarioRepository;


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

    @Transactional
    public void aceitarConviteCorretorLogado(String token) {
        Convite conviteAtivo = conviteValidator.validaTokenEObterConvite(token);
        Conta novaConta = conviteAtivo.getConta();

        Conta contaAntiga = getContaLogada();
        Corretor corretorAtivo = getCorretorAtivo();
        CorretorConta corretorContaAntigo = getCorretorContaAtivo(corretorAtivo);
        CorretorConta novoCorretorConta = criarCorretorConta(corretorAtivo, novaConta);

        corretorContaAntigo.setDeletedAt(LocalDateTime.now());
        novaConta.adicionarCorretorConta(novoCorretorConta);

        contaAntiga.removerCorretorConta(corretorContaAntigo);

        Usuario usuario = corretorAtivo.getUsuario();
        usuario.setConta(novaConta);

        conviteAtivo.setStatusConvite(StatusConviteEnum.ACEITO);
        usuario.setPerfilUsuario(Set.of(conviteAtivo.getPerfilUsuario()));

        salvaEntidades(corretorContaAntigo, novoCorretorConta, usuario, conviteAtivo);
    }

    public UsuarioCredencialResponseDTO aceitarConviteNovoUsuario(AceitarConviteCadastroRequestDTO aceitarConviteDto, String token) {
        Convite conviteAtivo = conviteValidator.validaTokenEObterConvite(token);

        AceitarConviteCadastroResponseDTO aceitarConviteCadastroResponseDTO = authService.CriarUsuarioNovoUsuarioPorConvite(
                aceitarConviteDto, conviteAtivo
        );
        conviteAtivo.setStatusConvite(StatusConviteEnum.ACEITO);
        conviteRepository.save(conviteAtivo);

        return aceitarConviteCadastroResponseDTO.credencialResponseDTO();
    }

    private void salvaEntidades(CorretorConta corretorContaAntigo, CorretorConta novoCorretorConta,
                                Usuario usuario, Convite conviteAtivo) {
        corretorContaRepository.save(corretorContaAntigo);
        corretorContaRepository.save(novoCorretorConta);
        usuarioRepository.save(usuario);
        conviteRepository.save(conviteAtivo);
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

    private Corretor getCorretorAtivo() {
        return serviceUtils.obterCorretorLogado();
    }

    private CorretorConta getCorretorContaAtivo(Corretor corretor) {
        return corretor.getCorretorContas().stream()
                .filter(cc -> cc.getDeletedAt() == null)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Corretor sem conta ativa"));
    }

    private CorretorConta criarCorretorConta(Corretor corretor, Conta conta) {
        return CorretorConta.builder()
                .corretor(corretor)
                .conta(conta)
                .emailProfissional(conta.getEmailResponsavel())
                .build();
    }

    private static @NonNull ImobiliariaLinkDTO getImobiliaria(Conta contaLogada) {
        return new ImobiliariaLinkDTO(
                contaLogada.getNome(),
                contaLogada.getDocumento(),
                contaLogada.getTelefoneResponsavel(),
                contaLogada.getEmailResponsavel()
        );
    }
}
