package com.nerdev.auxcorretor.validation;

import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.model.Imovel;
import com.nerdev.auxcorretor.model.enums.CompartilhamentoImovelEnum;
import com.nerdev.auxcorretor.model.enums.StatusImovelEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ImovelValidator {


    public void validaCadastroImovel(Imovel imovel) {
        camposObrigatoriosCreate(imovel);
        validaStatusCriacao(imovel);
    }

    public void validaAtualizar(Imovel imovelPersistido, Imovel imovelAtualizado) {
        validarMudancaStatus(imovelPersistido.getStatusImovel(), imovelAtualizado.getStatusImovel());
    }

    public void validaInativar(Imovel imovel) {
        StatusImovelEnum statusImovel = StatusImovelEnum.INATIVO;
        validarMudancaStatus(imovel.getStatusImovel(), statusImovel);
    }

    public void validaReativar(Imovel imovel) {
        StatusImovelEnum statusImovel = StatusImovelEnum.DISPONIVEL;
        validarMudancaStatus(imovel.getStatusImovel(), statusImovel);
    }

    public void validaVisibilidade(Imovel imovelEncontrado, UUID corretorLogado) {
        if (imovelEncontrado.getCorretorResponsavel().getId().equals(corretorLogado)) {
            return;
        }
        if (imovelEncontrado.getStatusImovel().isFinalizado() || imovelEncontrado.getCompartilhamentoImovel() == CompartilhamentoImovelEnum.PRIVADO) {
            throw new BusinessException("Imovel não encontra-se disponivel para visualização");
        }
    }

    private void camposObrigatoriosCreate(Imovel imovel) {
        if (isNullOrBlank(imovel.getTitulo()) || imovel.getValor() == null
                || imovel.getFinalidadeImovel() == null || imovel.getTipoImovel() == null
        ) {
            throw new BusinessException("Todos os campos obrigatorios devem ser preenchidos.");
        }

    }

    private void validaStatusCriacao(Imovel imovel) {
        if (!StatusImovelEnum.DISPONIVEL.equals(imovel.getStatusImovel())) {
            throw new BusinessException("O status de criação do imovel deve ser DISPONIVEL.");
        }
    }

    private boolean isNullOrBlank(String valor) {
        return (valor == null || valor.isBlank());
    }


    private void validarMudancaStatus(StatusImovelEnum statusPersistido, StatusImovelEnum statusAtualizado) {

        if (statusAtualizado == null || statusAtualizado.equals(statusPersistido)) {
            return;
        }

        if (!statusPersistido.podeTransicionarPara(statusAtualizado)) {
            throw new BusinessException("Transição de status não permitida");
        }

    }
}
