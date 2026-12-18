package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.builder.ContaBuilder;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.exception.DuplicateEntityException;
import com.nerdev.auxcorretor.repository.ContaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContaValidatorTest {

    @Mock
    private ContaRepository contaRepository;

    @InjectMocks
    private ContaValidator contaValidator;

    // --- validaCadastro ---

    @Test
    @DisplayName("Deve cadastrar conta com sucesso quando nome, documento e email forem únicos")
    void deveTerSucessoAoCadastrarConta() {
        var novaConta = ContaBuilder.novaContaIndividualValidaSemDependencias().build();

        when(contaRepository.existsByNomeIgnoreCase(
                novaConta.getNome())).thenReturn(false);
        when(contaRepository.existsByDocumentoIgnoreCase(
                novaConta.getDocumento())).thenReturn(false);
        when(contaRepository.findByEmailResponsavel(
                novaConta.getEmailResponsavel())).thenReturn(Optional.empty());

        assertThatCode(() -> contaValidator.validaCadastro(novaConta))
                .doesNotThrowAnyException();

        verify(contaRepository, times(1)).existsByNomeIgnoreCase(
                novaConta.getNome());
        verify(contaRepository, times(1)).existsByDocumentoIgnoreCase(
                novaConta.getDocumento());
        verify(contaRepository, times(1)).findByEmailResponsavel(
                novaConta.getEmailResponsavel());
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando nome da conta já existir no cadastro")
    void deveLancarExcecao_QuandoNomeDaContaJaExistirNoCadastro() {
        var novaConta = ContaBuilder.novaContaIndividualValidaSemDependencias().build();

        when(contaRepository.existsByNomeIgnoreCase(
                novaConta.getNome())).thenReturn(true);

        assertThatThrownBy(() -> contaValidator.validaCadastro(novaConta))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Ja existe uma conta com o nome informado.");

        verify(contaRepository, times(1)).existsByNomeIgnoreCase(
                novaConta.getNome());
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando documento da conta já existir no cadastro")
    void deveLancarExcecao_QuandoDocumentoDaContaJaExistirNoCadastro() {
        var novaConta = ContaBuilder.novaContaIndividualValidaSemDependencias().build();

        when(contaRepository.existsByNomeIgnoreCase(
                novaConta.getNome())).thenReturn(false);
        when(contaRepository.existsByDocumentoIgnoreCase(
                novaConta.getDocumento())).thenReturn(true);

        assertThatThrownBy(() -> contaValidator.validaCadastro(novaConta))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Ja existe uma conta com o documento informado.");

        verify(contaRepository, times(1)).existsByDocumentoIgnoreCase(
                novaConta.getDocumento());
    }

    @Test
    @DisplayName("Deve lançar DuplicateEntityException quando email do responsável já estiver em uso no cadastro")
    void deveLancarExcecao_QuandoEmailDoResponsavelJaEstiverEmUsoNoCadastro() {
        var novaConta = ContaBuilder.novaContaIndividualValidaSemDependencias().build();
        var outraConta = ContaBuilder.contaIndividualValidaSemDependencias().build();

        when(contaRepository.existsByNomeIgnoreCase(
                novaConta.getNome())).thenReturn(false);
        when(contaRepository.existsByDocumentoIgnoreCase(
                novaConta.getDocumento())).thenReturn(false);
        when(contaRepository.findByEmailResponsavel(
                novaConta.getEmailResponsavel())).thenReturn(Optional.of(outraConta));

        assertThatThrownBy(() -> contaValidator.validaCadastro(novaConta))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessage("Dados informados já estão em uso.");

        verify(contaRepository, times(1)).findByEmailResponsavel(
                novaConta.getEmailResponsavel());
    }

    // --- validarContaOperacional ---

    @Test
    @DisplayName("Deve validar conta operacional com sucesso quando não expirada, acesso liberado e email da própria conta")
    void deveTerSucessoAoValidarContaOperacional() {
        var conta = ContaBuilder.contaIndividualValidaSemDependencias().build();

        when(contaRepository.findByEmailResponsavel(
                conta.getEmailResponsavel())).thenReturn(Optional.of(conta));

        assertThatCode(() -> contaValidator.validarContaOperacional(conta))
                .doesNotThrowAnyException();

        verify(contaRepository, times(1)).findByEmailResponsavel(
                conta.getEmailResponsavel());
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando conta estiver expirada")
    void deveLancarExcecao_QuandoContaEstiverExpirada() {
        var contaExpirada = ContaBuilder.contaIndividualValidaExpirada().build();

        assertThatThrownBy(() -> contaValidator.validarContaOperacional(contaExpirada))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Conta expirada");

        verifyNoInteractions(contaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando conta estiver com acesso bloqueado")
    void deveLancarExcecao_QuandoContaEstiverComAcessoBloqueado() {
        var contaCancelada = ContaBuilder.contaIndividualValidaCancelada().build();

        assertThatThrownBy(() -> contaValidator.validarContaOperacional(contaCancelada))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Conta com acesso bloqueado");
        verifyNoInteractions(contaRepository);
    }

    @Test
    @DisplayName("Deve lançar DuplicateEntityException quando email do responsável pertencer a outra conta")
    void deveLancarExcecao_QuandoEmailPertencerAOutraConta() {
        var conta = ContaBuilder.contaIndividualValidaSemDependencias().build();
        var outraConta = ContaBuilder.contaIndividualValidaSemDependencias().build();

        when(contaRepository.findByEmailResponsavel(
                conta.getEmailResponsavel()
        )).thenReturn(Optional.of(outraConta));

        assertThatThrownBy(() -> contaValidator.validarContaOperacional(conta))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessage("E-mail já está em uso por outra conta.");

        verify(contaRepository, times(1)).findByEmailResponsavel(
                conta.getEmailResponsavel()
        );
    }

    // --- validaSuspenderOuInativar ---

    @Test
    @DisplayName("Deve validar inativar com sucesso quando conta estiver ATIVA")
    void deveTerSucessoAoInativarContaAtiva() {
        var contaAtiva = ContaBuilder.contaIndividualValidaSemDependencias().build();

        assertThatCode(() -> contaValidator.validaSuspenderOuInativar(contaAtiva))
                .doesNotThrowAnyException();

        verifyNoInteractions(contaRepository);
    }

    @Test
    @DisplayName("Deve validar suspender com sucesso quando conta estiver TRIAL")
    void deveTerSucessoAoSuspenderContaAtiva() {
        var contaTrial = ContaBuilder.contaIndividualTrialValidaSemDependencias().build();

        assertThatCode(() -> contaValidator.validaSuspenderOuInativar(contaTrial))
                .doesNotThrowAnyException();

        verifyNoInteractions(contaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao suspender conta que não permite transição")
    void deveLancarExcecao_QuandoSuspenderEmStatusInvalido() {
        var contaCancelada = ContaBuilder.contaIndividualValidaCancelada().build();

        assertThatThrownBy(() -> contaValidator.validaSuspenderOuInativar(contaCancelada))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Conta não pode ser suspensa ou cancelada.");

        verifyNoInteractions(contaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao inativar conta que não permite transição")
    void deveLancarExcecao_QuandoInativarContaEmStatusInvalido() {
        var contaCancelada = ContaBuilder.contaIndividualValidaCancelada().build();

        assertThatThrownBy(() -> contaValidator.validaSuspenderOuInativar(contaCancelada))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Conta não pode ser suspensa ou cancelada.");

        verifyNoInteractions(contaRepository);
    }
}