package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.builder.ClienteBuilder;
import com.nerdev.auxcorretor.builder.CorretorBuilder;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.exception.DuplicateEntityException;
import com.nerdev.auxcorretor.exception.RequiredFieldException;
import com.nerdev.auxcorretor.model.Corretor;
import com.nerdev.auxcorretor.repository.ClienteRepository;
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
class ClienteValidatorTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteValidator clienteValidator;

    private final Corretor corretorPadrao = CorretorBuilder.corretorValidoSemDependencias().build();

    // --- validaSalvar ---

    @Test
    @DisplayName("Deve validar cadastro de cliente com sucesso.")
    void deveTerSucessoAoCadastrarCliente() {
        var cliente = ClienteBuilder.novoClienteValido(corretorPadrao).build();

        when(clienteRepository.findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.empty());

        when(clienteRepository.findByCpfAndCorretorId(
                eq(cliente.getCpf()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.empty());

        assertThatCode(() -> clienteValidator.validaSalvar(cliente, corretorPadrao.getId())).doesNotThrowAnyException();

        verify(clienteRepository, times(1)).findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        );

        verify(clienteRepository, times(1)).findByCpfAndCorretorId(
                eq(cliente.getCpf()), eq(corretorPadrao.getId())
        );
    }

    @Test
    @DisplayName("Deve validar cadastro de cliente com sucesso quando email e cpf forem nulos ou em branco")
    void deveTerSucessoAoCadastrarClienteSemEmailECpf() {
        var cliente = ClienteBuilder.novoClienteValidoSemEmailECpf(corretorPadrao).build();
        assertThatCode(() -> clienteValidator.validaSalvar(cliente, corretorPadrao.getId()))
                .doesNotThrowAnyException();

        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Deve lançar RequiredFieldException quando nome ou telefone forem nulos ou em branco")
    void deveLancarExcecao_QuandoCamposObrigatoriosForemInvalidosNoCadastro() {
        var cliente = ClienteBuilder.novoClienteInvalidoSemNome(corretorPadrao).build();

        assertThatThrownBy(() -> clienteValidator.validaSalvar(cliente, corretorPadrao.getId()))
                .isInstanceOf(RequiredFieldException.class)
                .hasMessage("Campos obrigatórios não informados.");
        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Deve lançar DuplicateEntityException quando email já estiver em uso no cadastro")
    void deveLancarExcecao_QuandoEmailJaEstiverEmUsoNoCadastro() {
        var cliente = ClienteBuilder.novoClienteValido(corretorPadrao).build();
        var outroCliente = ClienteBuilder.clienteValidoAtivo().build();

        when(clienteRepository.findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.of(outroCliente));

        assertThatThrownBy(() -> clienteValidator.validaSalvar(cliente, corretorPadrao.getId()))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessage("Dados informados já estão em uso.");

        verify(clienteRepository, times(1)).findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        );
    }

    @Test
    @DisplayName("Deve lançar DuplicateEntityException quando cpf já estiver em uso no cadastro")
    void deveLancarExcecao_QuandoCpfJaEstiverEmUsoNoCadastro() {
        var novoCliente = ClienteBuilder.novoClienteValido(corretorPadrao).build();
        var clienteValido = ClienteBuilder.clienteValidoAtivo().build();


        when(clienteRepository.findByEmailAndCorretorId(
                eq(novoCliente.getEmail()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.empty());


        when(clienteRepository.findByCpfAndCorretorId(
                eq(novoCliente.getCpf()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.of(clienteValido));

        assertThatThrownBy(() -> clienteValidator.validaSalvar(novoCliente, corretorPadrao.getId()))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessage("Dados informados já estão em uso.");

    }

    // --- validaAtualizar ---

    @Test
    @DisplayName("Deve atualizar cliente com sucesso")
    void deveTerSucessoAoAtualizarCliente() {
        var cliente = ClienteBuilder.clienteValidoAtivoComOutroTelefone().build();

        when(clienteRepository.findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.of(cliente));

        when(clienteRepository.findByCpfAndCorretorId(
                eq(cliente.getCpf()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.of(cliente));

        assertThatCode(() -> clienteValidator.validaAtualizar(cliente, corretorPadrao.getId()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve lançar DuplicateEntityException quando email já pertencer a outro cliente na atualização")
    void deveLancarExcecao_QuandoEmailPertencerAOutroClienteNaAtualizacao() {
        var cliente = ClienteBuilder.clienteValidoAtivo().build();
        var outroCliente = ClienteBuilder.clienteValidoAtivoComOutroTelefone().build();

        when(clienteRepository.findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.of(outroCliente));

        assertThatThrownBy(() -> clienteValidator.validaAtualizar(cliente, corretorPadrao.getId()))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessage("Dados informados já estão em uso.");

        verify(clienteRepository, times(1)).findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        );
    }

    @Test
    @DisplayName("Deve lançar DuplicateEntityException quando cpf já pertencer a outro cliente na atualização")
    void deveLancarExcecao_QuandoCpfPertencerAOutroClienteNaAtualizacao() {
        var cliente = ClienteBuilder.clienteValidoAtivo().build();
        var outroCliente = ClienteBuilder.clienteValidoAtivoComOutroTelefone().build();

        when(clienteRepository.findByEmailAndCorretorId(
                eq(cliente.getEmail()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.empty());

        when(clienteRepository.findByCpfAndCorretorId(
                eq(cliente.getCpf()), eq(corretorPadrao.getId())
        )).thenReturn(Optional.of(outroCliente));

        assertThatThrownBy(() -> clienteValidator.validaAtualizar(cliente, corretorPadrao.getId()))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessage("Dados informados já estão em uso.");

        verify(clienteRepository, times(1)).findByCpfAndCorretorId(
                eq(cliente.getCpf()), eq(corretorPadrao.getId())
        );
    }

    // --- validaDeletar ---

    @Test
    @DisplayName("Deve validar exclusão de cliente com sucesso quando estiver ativo")
    void deveTerSucessoAoDeletarClienteAtivo() {
        var  cliente = ClienteBuilder.clienteValidoAtivo().build();
        assertThatCode(() -> clienteValidator.validaDeletar(cliente)).doesNotThrowAnyException();
        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar deletar cliente já inativo")
    void deveLancarExcecao_QuandoDeletarClienteJaInativo() {
        var cliente = ClienteBuilder.clienteValidoInativo().build();
        assertThatThrownBy(() -> clienteValidator.validaDeletar(cliente))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Cliente já está inativo.");
        verifyNoInteractions(clienteRepository);
    }
}