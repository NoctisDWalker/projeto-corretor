package com.nerdev.auxcorretor.controller.docs;

import com.nerdev.auxcorretor.dto.email.AceitarConviteCadastroRequestDTO;
import com.nerdev.auxcorretor.dto.email.AceitarConviteCadastroResponseDTO;
import com.nerdev.auxcorretor.dto.email.ConviteRequestDTO;
import com.nerdev.auxcorretor.dto.email.ConviteResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Convites", description = "Gestão de convites e vinculação de corretores.")
public interface ConvitesDoc {

    @Operation(
            summary = "Criar e enviar convite",
            description = "Gera um token criptográfico de 48 horas e dispara um e-mail HTML com o link de aceite para o corretor alvo. Rota restrita para administradores de imobiliárias.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Convite criado e e-mail enviado com sucesso."),
            @ApiResponse(responseCode = "400", description = "Dados do payload inválidos ou mal formatados."),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado ou token JWT ausente."),
            @ApiResponse(responseCode = "403", description = "Usuário não possui o perfil de imobiliária necessário."),
            @ApiResponse(responseCode = "422", description = "Já existe um convite pendente ativo para este mesmo e-mail nesta imobiliária.")
    })
    ResponseEntity<ConviteResponseDTO> criarConvite(ConviteRequestDTO conviteRequestDTO);

    @Operation(
            summary = "Aceitar convite com cadastro de usuário novo",
            description = "Rota pública utilizada por corretores que receberam o e-mail mas ainda não possuem conta no sistema. Consome o token, cria o Usuário, a Credencial e o perfil de Corretor herdando a conta da imobiliária de forma automática."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário e perfil de corretor criados, e vínculo com a imobiliária ativado."),
            @ApiResponse(responseCode = "400", description = "Dados de cadastro inválidos ou em desacordo com as regras de validação."),
            @ApiResponse(responseCode = "404", description = "O token informado não existe na base de dados."),
            @ApiResponse(responseCode = "422", description = "O convite já foi processado anteriormente ou o prazo de validade de 48 horas expirou.")
    })
    ResponseEntity<AceitarConviteCadastroResponseDTO> aceitarConviteNovoUsuario(
            AceitarConviteCadastroRequestDTO requestDTO,
            @Parameter(description = "Token UUID gerado no link do e-mail de convite", required = true) String token);

    @Operation(
            summary = "Aceitar convite como corretor logado",
            description = "Rota restrita utilizada por corretores que já possuem conta no sistema e desejam migrar de imobiliária. Efetua o soft delete do vínculo antigo e transfere o usuário de forma atômica.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Vínculo anterior encerrado e transferência para a nova imobiliária concluída com sucesso."),
            @ApiResponse(responseCode = "401", description = "Corretor não autenticado."),
            @ApiResponse(responseCode = "404", description = "Token não encontrado ou corretor logado não possui um vínculo ativo anterior."),
            @ApiResponse(responseCode = "422", description = "O convite já foi aceito/recusado ou está expirado no tempo.")
    })
    ResponseEntity<Void> aceitarConvitePorCorretorLogado(
            @Parameter(description = "Token UUID gerado no link do e-mail de convite", required = true) String token);
}
