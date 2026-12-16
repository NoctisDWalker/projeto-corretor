package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.builder.CorretorBuilder;
import com.nerdev.auxcorretor.builder.ImovelBuilder;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.model.Corretor;
import com.nerdev.auxcorretor.model.enums.CompartilhamentoImovelEnum;
import com.nerdev.auxcorretor.model.enums.StatusImovelEnum;
import com.nerdev.auxcorretor.model.enums.TipoImovelEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ImovelValidatorTest {
    /**
     * Testes unitários em {@link ImovelValidator}
     */


    private final ImovelValidator imovelValidator = new ImovelValidator();
    private final Corretor corretor = CorretorBuilder.corretorValidoSemDependencias().build();

    @Test
    @DisplayName("Deve validar novo cadastro com sucesso")
    void deveCadastrarImovelComSucesso() {
        var imovel = ImovelBuilder.imovelValido(corretor).build();

        assertThatCode(() -> imovelValidator.validaCadastroImovel(imovel))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve atualizar novo cadastro com sucesso")
    void deveAtualizarImovelComSucesso() {
        var imovelAntigo = ImovelBuilder.imovelValido(corretor).build();
        var imovelNovo = ImovelBuilder.imovelValido(corretor).build();
        imovelNovo.setTipoImovel(TipoImovelEnum.APARTAMENTO);

        assertThatCode(() -> imovelValidator.validaAtualizar(imovelAntigo, imovelNovo))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve inativar cadastro com sucesso")
    void deveInativarComSucesso() {
        var imovel = ImovelBuilder.imovelValido(corretor).build();

        assertThatCode(() -> imovelValidator.validaInativar(imovel))
                .doesNotThrowAnyException();
        assertThat(imovel.getStatusImovel().isFinalizado()).isFalse();
    }

    @Test
    @DisplayName("Deve reativar cadastro com sucesso")
    void deveReativarImovelComSucesso() {
        var imovel = ImovelBuilder.imovelValidoInativo(corretor).build();

        assertThatCode(() -> imovelValidator.validaReativar(imovel))
                .doesNotThrowAnyException();
        assertThat(imovel.getStatusImovel().isFinalizado()).isTrue();
    }

    @Test
    @DisplayName("Deve permitir visualização do imovel com sucesso quando for o mesmo corretor")
    void devePermitirVisibilidadeComSucessoNoMesmoCorretor() {
        var imovel = ImovelBuilder.imovelValido(corretor).build();

        assertThatCode(() -> imovelValidator.validaVisibilidade(imovel, corretor.getId()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve permitir visualização do imovel com sucesso quando for outro corretor")
    void devePermitirVisibilidadeComSucessoDeOutroCorretor() {
        var outroCorretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var imovel = ImovelBuilder.imovelValido(corretor).build();
        imovel.setCompartilhamentoImovel(CompartilhamentoImovelEnum.COMPARTILHADO);

        assertThatCode(() -> imovelValidator.validaVisibilidade(imovel, outroCorretor.getId()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando algum campo obrigatorio não for preenchido")
    void deveLancarExcecao_QuandoAlgumCampoObrigatorioNaoForPreenchido() {
        var imovel = ImovelBuilder.imovelValido(corretor).build();
        imovel.setValor(null);

        assertThatThrownBy(() -> imovelValidator.validaCadastroImovel(imovel))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Todos os campos obrigatorios devem ser preenchidos.");
    }

    @Test
    @DisplayName("Deve lançar BusinessException o status de criação não for DISPONIVEL")
    void deveLancarExcecao_QuandoOStatusDeNovoCadastroNaoForDisponivel() {
        var imovel = ImovelBuilder.imovelValido(corretor).build();
        imovel.setStatusImovel(StatusImovelEnum.RESERVADO);

        assertThatThrownBy(() -> imovelValidator.validaCadastroImovel(imovel))
                .isInstanceOf(BusinessException.class)
                .hasMessage("O status de criação do imovel deve ser DISPONIVEL.");
    }

    @Test
    @DisplayName("Deve lançar BusinessException a transição de status não for permitida")
    void deveLancarExcecao_QuandoTransicaoDeStatusForProibida() {
        var imovelPersistido = ImovelBuilder.imovelValidoVendido(corretor).build();
        var imovelAtualizado = ImovelBuilder.imovelValido(corretor).build();
        imovelAtualizado.setStatusImovel(StatusImovelEnum.ALUGADO);

        assertThatThrownBy(() -> imovelValidator.validaAtualizar(imovelPersistido, imovelAtualizado))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Transição de status não permitida");
    }

    @Test
    @DisplayName("Deve lançar BusinessException visibilidade do imovel for PRIVADA")
    void deveLancarExcecao_QuandoVisibilidadeDoImovelForPrivada() {
        var outroCorretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var imovel = ImovelBuilder.imovelValido(corretor).build();
        imovel.setCompartilhamentoImovel(CompartilhamentoImovelEnum.PRIVADO);

        assertThatThrownBy(() -> imovelValidator.validaVisibilidade(imovel, outroCorretor.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Imovel não encontra-se disponivel para visualização");
    }

    @Test
    @DisplayName("Deve lançar BusinessException o imovel estiver com status finalizado")
    void deveLancarExcecao_QuandoOStatusDoImovelForFinal() {
        var outroCorretor = CorretorBuilder.corretorValidoSemDependencias().build();
        var imovel = ImovelBuilder.imovelValidoInativo(corretor).build();
        imovel.setCompartilhamentoImovel(CompartilhamentoImovelEnum.COMPARTILHADO);

        assertThatThrownBy(() -> imovelValidator.validaVisibilidade(imovel, outroCorretor.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Imovel não encontra-se disponivel para visualização");
    }

}