package com.nerdev.auxcorretor.mapper;

import com.nerdev.auxcorretor.builder.ClienteBuilder;
import com.nerdev.auxcorretor.dto.cliente.ClienteUpdateRequestDTO;
import com.nerdev.auxcorretor.model.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Testes no método de update no mapper de Cliente.")
class ClienteMapperTest {
    /**
     * Testes unitários em {@link ClienteMapper}
     */

    private ClienteMapper clienteMapper;

    @BeforeEach
    void setUp() {
        this.clienteMapper = new ClienteMapperImpl();
    }

    @Test
    @DisplayName("Deve manter os dados antigos da entidade quando o DTO de update for parcial.")
    void deveManterOsDadosAntigos_QuandoDtoDeUpdatePossuirCamposNulos() {
        Cliente clienteOriginal = ClienteBuilder.clienteValidoAtivo().build();

        ClienteUpdateRequestDTO updateRequest = new ClienteUpdateRequestDTO(
                "Cliente 01 Com Nome Atualizado",
                null,
                null,
                null,
                null
        );

        clienteMapper.updateEntity(clienteOriginal, updateRequest);

        assertThat(clienteOriginal.getNome()).isEqualTo("Cliente 01 Com Nome Atualizado");
        assertThat(clienteOriginal.getEmail()).isEqualTo("email@gmail.com");
        assertThat(clienteOriginal.getCpf()).isEqualTo("90354017004");
    }

}