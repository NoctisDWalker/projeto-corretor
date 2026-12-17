package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.builder.AtendimentoBuilder;
import com.nerdev.auxcorretor.builder.CorretorBuilder;
import com.nerdev.auxcorretor.builder.ImovelBuilder;
import com.nerdev.auxcorretor.builder.VisitaBuilder;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.model.Atendimento;
import com.nerdev.auxcorretor.model.Corretor;
import com.nerdev.auxcorretor.model.Imovel;
import com.nerdev.auxcorretor.repository.VisitaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class VisitaValidatorTest {
    /**
     * Testes unitários em {@link VisitaValidator}
     */

    @Mock
    private VisitaRepository visitaRepository;

    @InjectMocks
    private VisitaValidator visitaValidator;

    private final Corretor corretorPadrao = CorretorBuilder.corretorValidoSemDependencias().build();
    private final Atendimento atendimentoPadrao = AtendimentoBuilder.atendimentoValidoEmAbertoSemVisitas().build();
    private final Imovel imovelPadrao = ImovelBuilder.imovelValido(corretorPadrao).build();

    // --- validaCadastro ---

    @Test
    @DisplayName("Deve cadastrar visita com sucesso")
    void deveTerSucessoAoCadastrarVisita() {
        var visita = VisitaBuilder.novaVisitaValida(atendimentoPadrao, imovelPadrao).build();

        when(visitaRepository.existsByAtendimentoAndDataHoraAgendada(
                eq(atendimentoPadrao), eq(visita.getDataHoraAgendada()))
        ).thenReturn(false);

        assertThatCode(() -> visitaValidator.validaCadastro(visita, atendimentoPadrao))
                .doesNotThrowAnyException();

        verify(visitaRepository, times(1)).existsByAtendimentoAndDataHoraAgendada(
                eq(atendimentoPadrao), eq(visita.getDataHoraAgendada()));
    }

    @Test
    @DisplayName("Deve lançar BusinessException algum campo obrigatorio for nulo no cadastro")
    void deveLancarExcecao_QuandoAlgumCampoObrigatorioForNuloNoCadastro() {
        var visita = VisitaBuilder.novaVisitaInvalidaDataHoraAgendadaNull(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaCadastro(visita, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Todos os campos Imovel e DataHoraAgendada devem ser preenchidos.");

        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando status inicial da visita não for AGENDADA")
    void deveLancarExcecao_QuandoStatusInicialNaoForAgendada() {
        var visita = VisitaBuilder.novaVisitaInvalidaStatusRealizada(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaCadastro(visita, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Visita deve ser criada com o status agendado");
        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao cadastrar visita para atendimento finalizado")
    void deveLancarExcecao_QuandoCadastrarParaAtendimentoFinalizado() {
        var atendimentoFinalizado = AtendimentoBuilder.atendimentoValidoFinalizadoSemVisitas().build();
        var visita = VisitaBuilder.novaVisitaValida(atendimentoFinalizado, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaCadastro(visita, atendimentoFinalizado))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Não é possível agendar visita para atendimento finalizado.");
        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando data agendada da visita estiver no passado")
    void deveLancarExcecao_QuandoDataAgendadaEstiverNoPassado() {
        var visita = VisitaBuilder.novaVisitaInvalidaComDataAgendadaNoPassado(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaCadastro(visita, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Data da visita deve ser futura.");

        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando já existir visita no mesmo horário no cadastro")
    void deveLancarExcecao_QuandoHorarioJaEstiverOcupadoNoCadastro() {
        var visita = VisitaBuilder.novaVisitaValida(atendimentoPadrao, imovelPadrao).build();

        when(visitaRepository.existsByAtendimentoAndDataHoraAgendada(
                eq(atendimentoPadrao), eq(visita.getDataHoraAgendada())
        )).thenReturn(true);

        assertThatThrownBy(() -> visitaValidator.validaCadastro(visita, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Já existe uma visita agendada para esta data e hora.");

        verify(visitaRepository, times(1)).existsByAtendimentoAndDataHoraAgendada(
                eq(atendimentoPadrao), eq(visita.getDataHoraAgendada()
                ));
    }

    // --- validaAtualizar ---

    @Test
    @DisplayName("Deve atualizar visita sem alterar data com sucesso quando data persistida for futura")
    void deveTerSucessoAoAtualizarSemAlterarDataComDataFutura() {
        var visitaPersistida = VisitaBuilder.visitaValidaAgendada(atendimentoPadrao, imovelPadrao).build();
        var visitaNova = VisitaBuilder.visitaValidaAtualizadaInteresseClienteAlto(atendimentoPadrao, imovelPadrao).build();

        when(visitaRepository.existsByAtendimentoAndDataHoraAgendadaAndIdNot(
                eq(atendimentoPadrao), eq(visitaNova.getDataHoraAgendada()), eq(visitaNova.getId()))
        ).thenReturn(false);

        assertThatCode(() -> visitaValidator.validaAtualizar(visitaPersistida, visitaNova, atendimentoPadrao))
                .doesNotThrowAnyException();

        verify(visitaRepository, times(1)).existsByAtendimentoAndDataHoraAgendadaAndIdNot(
                eq(atendimentoPadrao), eq(visitaNova.getDataHoraAgendada()), eq(visitaNova.getId())
        );
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao atualizar visita sem alterar data quando data persistida já passou")
    void deveLancarExcecao_QuandoAtualizarSemAlterarDataComDataPersistidaNoPassado() {
        var visitaPersistida = VisitaBuilder.visitaValidaAgendada(atendimentoPadrao, imovelPadrao).build();
        var visitaNova = VisitaBuilder.visitaValidaAtualizadaInteresseClienteAlto(atendimentoPadrao, imovelPadrao).build();
        visitaNova.setDataHoraAgendada(null);
        visitaPersistida.setDataHoraAgendada(visitaPersistida.getDataHoraAgendada().minusDays(1));

        assertThatThrownBy(() -> visitaValidator.validaAtualizar(visitaPersistida, visitaNova, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Data da visita deve ser futura.");

        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar atualizar visita já finalizada")
    void deveLancarExcecao_QuandoAtualizarVisitaFinalizada() {
        var visitaPersistida = VisitaBuilder.visitaValidaRealizada(atendimentoPadrao, imovelPadrao).build();
        var visitaNova = VisitaBuilder.visitaValidaAtualizadaInteresseClienteAlto(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaAtualizar(visitaPersistida, visitaNova, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Visitas finalizadas não podem sofrer alterações.");

        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando já existir visita no mesmo horário ao atualizar")
    void deveLancarExcecao_QuandoHorarioJaEstiverOcupadoNaAtualizacao() {
        var visitaPersistida = VisitaBuilder.visitaValidaAgendada(atendimentoPadrao, imovelPadrao).build();
        var visitaNova = VisitaBuilder.visitaValidaAtualizadaInteresseClienteAlto(atendimentoPadrao, imovelPadrao).build();

        when(visitaRepository.existsByAtendimentoAndDataHoraAgendadaAndIdNot(
                eq(atendimentoPadrao), eq(visitaNova.getDataHoraAgendada()), eq(visitaNova.getId()))
        ).thenReturn(true);

        assertThatThrownBy(() -> visitaValidator.validaAtualizar(visitaPersistida, visitaNova, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Já existe uma visita agendada para esta data e hora.");

        verify(visitaRepository, times(1)).existsByAtendimentoAndDataHoraAgendadaAndIdNot(
                eq(atendimentoPadrao), eq(visitaNova.getDataHoraAgendada()), eq(visitaNova.getId())
        );
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando transição de status da visita for proibida")
    void deveLancarExcecao_QuandoTransicaoDeStatusForProibida() {
        var visitaAgendada = VisitaBuilder.visitaValidaAgendada(atendimentoPadrao, imovelPadrao).build();
        var visitaRealziada = VisitaBuilder.visitaValidaRealizada(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaAtualizar(visitaAgendada, visitaRealziada, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Não é permitido alterar status de AGENDADA para REALIZADA");
        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve finalizar visita com sucesso quando data realizada for válida")
    void deveTerSucessoAoFinalizarVisitaComDataRealizadaValida() {
        var visitaPersistida = VisitaBuilder.visitaValidaConfirmada(atendimentoPadrao, imovelPadrao).build();
        var visitaNova = VisitaBuilder.visitaValidaRealizada(atendimentoPadrao, imovelPadrao).build();

        assertThatCode(() -> visitaValidator.validaAtualizar(visitaPersistida, visitaNova, atendimentoPadrao))
                .doesNotThrowAnyException();

        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao finalizar visita sem informar data realizada")
    void deveLancarExcecao_QuandoFinalizarSemDataRealizada() {
        var visitaPersistida = VisitaBuilder.visitaValidaConfirmada(atendimentoPadrao, imovelPadrao).build();
        var visitaNova = VisitaBuilder.visitaInvalidaFinalizadaSemDataRealizada(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaAtualizar(visitaPersistida, visitaNova, atendimentoPadrao))
                .isInstanceOf(BusinessException.class)
                .hasMessage("A Data/Hora realizada, deve ser informada");
        verifyNoInteractions(visitaRepository);
    }

    // --- validaCancelar e validaReativar ---

    @Test
    @DisplayName("Deve cancelar visita com sucesso quando estiver ativa e atendimento em aberto")
    void deveTerSucessoAoCancelarVisita() {
        var visita = VisitaBuilder.visitaValidaConfirmada(atendimentoPadrao, imovelPadrao).build();

        assertThatCode(() -> visitaValidator.validaCancelar(visita)).doesNotThrowAnyException();
        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao cancelar visita que não permite cancelamento")
    void deveLancarExcecao_QuandoCancelarVisitaFinalizada() {
        var visita = VisitaBuilder.visitaValidaRealizada(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaCancelar(visita))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Visita não pode ser cancelada no status atual.");
        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve reativar visita com sucesso quando estiver CANCELADA e atendimento em aberto")
    void deveTerSucessoAoReativarVisita() {
        var visita = VisitaBuilder.visitaValidaCancelada(atendimentoPadrao, imovelPadrao).build();

        assertThatCode(() -> visitaValidator.validaReativar(visita)).doesNotThrowAnyException();
        verifyNoInteractions(visitaRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao reativar visita em status que não permite reativação")
    void deveLancarExcecao_QuandoReativarVisitaNaoCancelada() {
        var visita = VisitaBuilder.visitaValidaRealizada(atendimentoPadrao, imovelPadrao).build();

        assertThatThrownBy(() -> visitaValidator.validaReativar(visita))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Visita não pode ser reativada no status atual.");
        verifyNoInteractions(visitaRepository);
    }
}