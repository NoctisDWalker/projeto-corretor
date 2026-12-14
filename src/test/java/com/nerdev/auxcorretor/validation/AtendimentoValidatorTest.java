package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.builder.*;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.exception.RequiredFieldException;
import com.nerdev.auxcorretor.model.Atendimento;
import com.nerdev.auxcorretor.model.enums.StatusAtendimentoEnum;
import com.nerdev.auxcorretor.model.enums.StatusClienteEnum;
import com.nerdev.auxcorretor.repository.AtendimentoRepository;
import com.nerdev.auxcorretor.repository.ClienteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtendimentoValidatorTest {
    /**
     * Testes unitários em {@link AtendimentoValidator}
     */

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private AtendimentoValidator atendimentoValidator;


    @Test
    @DisplayName("Deve lançar com sucesso o atendimento")
    void deveTerSucessoAoCadastrarAtendimento(){
        var corretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var cliente = ClienteBuilder.clienteValidoAtivo().build();

        Atendimento atendimento = Atendimento.builder()
                .id(UUID.randomUUID())
                .corretor(corretor)
                .cliente(cliente)
                .statusAtendimento(StatusAtendimentoEnum.NOVO_LEAD)
                .observacoes("Teste de atendimento")
                .build();

        when(atendimentoRepository.existsByCorretorAndClienteAndStatusAtendimentoNotIn(
                eq(corretor), eq(cliente), any()
        )).thenReturn(false);

        assertThatCode(() -> atendimentoValidator.validaSalvar(atendimento))
                .doesNotThrowAnyException();

        verify(atendimentoRepository, times(1))
                .existsByCorretorAndClienteAndStatusAtendimentoNotIn(
                        eq(corretor), eq(cliente), any());
    }


    @Test
    @DisplayName("Deve alterar com sucesso o atendimento")
    void deveTerSucessoAoAtualizarAtendimento(){
        Atendimento atendimento = AtendimentoBuilder.atendimentoValidoEmAbertoSemVisitas().build();
        atendimento.setStatusAtendimento(StatusAtendimentoEnum.EM_ATENDIMENTO);

        assertThatCode(() -> atendimentoValidator.validaAtualizar(atendimento))
                .doesNotThrowAnyException();

        verifyNoInteractions(atendimentoRepository);
    }

    @Test
    @DisplayName("Deve inativar com sucesso o atendimento")
    void deveInativarAtendimentoComSucesso() {
        var atendimento = AtendimentoBuilder.atendimentoValidoEmAbertoSemVisitas().build();
        atendimento.setDataFim(LocalDateTime.now());
        atendimento.setStatusAtendimento(StatusAtendimentoEnum.INATIVO);

        assertThatCode(() -> atendimentoValidator.validaDeletar(atendimento))
                .doesNotThrowAnyException();

       verifyNoInteractions(atendimentoRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando o cliente estiver inativo")
    void deveLancarExcecao_QuandoClienteEstiverInativo() {
        var corretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var cliente = ClienteBuilder.clienteValidoAtivo().build();
        cliente.setStatusCliente(StatusClienteEnum.INATIVO);

        Atendimento atendimento = Atendimento.builder()
                .id(UUID.randomUUID())
                .corretor(corretor)
                .cliente(cliente)
                .statusAtendimento(StatusAtendimentoEnum.NOVO_LEAD)
                .observacoes("Teste de atendimento")
                .build();

        when(atendimentoRepository.existsByCorretorAndClienteAndStatusAtendimentoNotIn(
                eq(corretor), eq(cliente), any()
        )).thenReturn(false);

        assertThatThrownBy(() -> atendimentoValidator.validaSalvar(atendimento))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Não é possível iniciar atendimento para cliente inativo.");
    }

    @Test
    @DisplayName("Deve lançar RequiredFieldException quando um campo obrigatorio estiver nulo.")
    void deveValidarCamposObrigatorios() {
        var atendimento = AtendimentoBuilder.atendimentoValidoEmAbertoSemVisitas().build();
        atendimento.setStatusAtendimento(null);

        assertThatThrownBy(() -> atendimentoValidator.validaSalvar(atendimento))
                .isInstanceOf(RequiredFieldException.class)
                .hasMessage("Campos obrigatórios não informados.");
        verifyNoInteractions(atendimentoRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando um cliente já possuir atendimento ativo.")
    void deveLancarExcecao_QuandoJaAtendimentoAtivoComCliente() {
        var corretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var cliente = ClienteBuilder.clienteValidoAtivo().build();

        var atendimento = AtendimentoBuilder.atendimentoValidoEmAbertoSemVisitas()
                .corretor(corretor)
                .cliente(cliente)
                .build();

        when(atendimentoRepository.existsByCorretorAndClienteAndStatusAtendimentoNotIn(
                eq(corretor), eq(cliente), any()
        )).thenReturn(true);

        assertThatThrownBy(() -> atendimentoValidator.validaSalvar(atendimento))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Já existe atendimento ativo para este cliente e corretor.");

    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar modificar um atendimento finalizado")
    void deveLancarExcecao_QuandoAtendimentoPossuirStatusFinal() {
        var atendimento = AtendimentoBuilder.atendimentoValidoFinalizadoSemVisitas().build();

        assertThatThrownBy(() -> atendimentoValidator.validaAtualizar(atendimento))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Atendimento finalizado não pode ser alterado.");
        verifyNoInteractions(atendimentoRepository);

    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar inativar um atendimento com visitas")
    void deveLancarExecao_QuandoInativarAtendimentoComVisita() {
        var corretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var atendimento = AtendimentoBuilder.atendimentoValidoEmAbertoSemVisitas().build();
        var imovel = ImovelBuilder.imovelValido(corretor).build();
        var visita = VisitaBuilder.novaVisitaValidaAgendada(atendimento, imovel).build();

        atendimento.setVisitas(List.of(visita));

        assertThatThrownBy(() -> atendimentoValidator.validaDeletar(atendimento))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Atendimento possui visitas vinculadas");
        verifyNoInteractions(atendimentoRepository);

    }


}