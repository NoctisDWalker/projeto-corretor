package com.nerdev.auxcorretor.service;

import com.nerdev.auxcorretor.dto.conta.ContaCreateRequestDTO;
import com.nerdev.auxcorretor.dto.conta.ContaResponseDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorFindResponseDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorResponseDTO;
import com.nerdev.auxcorretor.dto.corretor.CorretorUpdateRequestDTO;
import com.nerdev.auxcorretor.dto.corretor.DesvincularCorretorRequestDTO;
import com.nerdev.auxcorretor.exception.BusinessException;
import com.nerdev.auxcorretor.exception.NotFoundException;
import com.nerdev.auxcorretor.mapper.CorretorMapper;
import com.nerdev.auxcorretor.model.Conta;
import com.nerdev.auxcorretor.model.Corretor;
import com.nerdev.auxcorretor.model.CorretorConta;
import com.nerdev.auxcorretor.model.Usuario;
import com.nerdev.auxcorretor.model.enums.PerfilUsuarioEnum;
import com.nerdev.auxcorretor.model.enums.PlanoEnum;
import com.nerdev.auxcorretor.model.enums.StatusContaEnum;
import com.nerdev.auxcorretor.model.enums.TipoContaEnum;
import com.nerdev.auxcorretor.repository.ContaRepository;
import com.nerdev.auxcorretor.repository.CorretorContaRepository;
import com.nerdev.auxcorretor.repository.CorretorRepository;
import com.nerdev.auxcorretor.repository.UsuarioRepository;
import com.nerdev.auxcorretor.repository.specs.CorretorSpecs;
import com.nerdev.auxcorretor.repository.specs.SpecificationBuilder;
import com.nerdev.auxcorretor.validation.CorretorValidator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class CorretorService {

    private final CorretorRepository corretorRepository;
    private final ContaRepository contaRepository;
    private final CorretorContaRepository corretorContaRepository;
    private final CorretorMapper corretorMapper;
    private final UsuarioRepository usuarioRepository;
    private final ContaService contaService;
    private final CorretorValidator corretorValidator;
    private final ServiceUtils serviceUtils;


    public CorretorResponseDTO atualizar(UUID id, CorretorUpdateRequestDTO dto) {
        Corretor corretorEncontrado = buscarCorretorNoEscopo(id);
        corretorValidator.validarAtualizar(corretorEncontrado);
        corretorMapper.updateEntity(corretorEncontrado, dto);

        Corretor corretorSalvo = corretorRepository.save(corretorEncontrado);

        return corretorMapper.toResponseDTO(corretorSalvo);
    }

    public void deletar(UUID id) {
        Corretor corretorEncontrado = buscarCorretorNoEscopo(id);
        corretorValidator.validarDeletar(corretorEncontrado);
        corretorEncontrado.setAtivo(false);
        corretorRepository.save(corretorEncontrado);
    }

    public void reativarCorretor(UUID id) {
        Corretor corretorEncontrado = buscarCorretorNoEscopo(id);
        if (corretorEncontrado.isAtivo()) {
            throw new BusinessException("Somente corretores inativos podem ser reativados");
        }
        corretorEncontrado.setAtivo(true);
        corretorRepository.save(corretorEncontrado);
    }

    @Transactional
    public void desvincularCorretor(DesvincularCorretorRequestDTO requestDto) {
        PlanoEnum plano = requestDto.plano();
        String telefone = requestDto.telefone();
        String email = requestDto.email();

        Corretor corretorLogado = getCorretor();
        Usuario usuarioLogado = getUsuarioLogado();
        CorretorConta corretorContaAtivo = corretorLogado.getCorretorContas().stream()
                .filter(x -> x.getDeletedAt() == null)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("CorretorConta não encontrado."));

        ContaCreateRequestDTO contaRequest = new ContaCreateRequestDTO(
                corretorLogado.getNome(),
                TipoContaEnum.INDIVIDUAL,
                corretorLogado.getCpf(),
                plano,
                StatusContaEnum.ATIVA,
                telefone,
                email
        );

        ContaResponseDTO contaResponse = contaService.criarConta(contaRequest);

        Conta novaConta = contaRepository.getReferenceById(contaResponse.contaId());

        usuarioLogado.setConta(novaConta);
        corretorContaAtivo.setDeletedAt(LocalDateTime.now());
        CorretorConta corretorConta = criarCorretorConta(corretorLogado, novaConta);

        Set<CorretorConta> historicoMutavel = new HashSet<>(corretorLogado.getCorretorContas());
        historicoMutavel.add(corretorConta);
        corretorLogado.setCorretorContas(historicoMutavel);

        Set<PerfilUsuarioEnum> novosPerfis = new HashSet<>();
        novosPerfis.add(PerfilUsuarioEnum.ROLE_CORRETOR_INDIVIDUAL);
        usuarioLogado.setPerfilUsuario(novosPerfis);

        corretorRepository.save(corretorLogado);
        usuarioRepository.save(usuarioLogado);
        corretorContaRepository.save(corretorConta);
    }

    public CorretorResponseDTO buscarCorretorPorId(UUID id) {
        Corretor corretorEncontrado = buscarCorretorNoEscopo(id);
        return corretorMapper.toResponseDTO(corretorEncontrado);
    }

    public List<CorretorResponseDTO> listarCorretores() {
        Conta contaLogado = getContaLogado();
        List<Corretor> corretores = corretorRepository.findAllByUsuarioContaIdAndUsuarioDeletedAtIsNull(contaLogado.getId());

        return corretorMapper.toDtoList(corretores);
    }

    public Page<CorretorFindResponseDTO> pesquisaCorretores(
            UUID id,
            String nome,
            String cpf,
            String creci,
            Integer pagina,
            Integer tamanho
    ) {

        Conta contaLogado = getContaLogado();

        Specification<Corretor> spec = new SpecificationBuilder<Corretor>()
                .and(id, CorretorSpecs::idEqual)
                .and(contaLogado.getId(), CorretorSpecs::contaIdEqual)
                .andIfNotBlank(nome, CorretorSpecs::nomeLike)
                .andIfNotBlank(cpf, CorretorSpecs::cpfLike)
                .andIfNotBlank(creci, CorretorSpecs::creciLike)
                .build();

        Pageable pageable = PageRequest.of(pagina, tamanho);
        Page<Corretor> page = corretorRepository.findAll(spec, pageable);
        return page.map(corretorMapper::toFindDto);
    }

    private Conta getContaLogado() {
        return serviceUtils.obterContaLogado();
    }

    private Corretor getCorretor() {
        return serviceUtils.obterCorretorLogado();
    }

    private Usuario getUsuarioLogado() {
        return serviceUtils.obterUsuarioLogado();
    }

    private Corretor buscarCorretorNoEscopo(UUID id) {
        Conta contaLogado = getContaLogado();
        corretorValidator.validaPertencimentoDoCorretorAlvo(id, contaLogado.getId());
        return corretorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Corretor não encontrado."));
    }

    private CorretorConta criarCorretorConta(Corretor corretor, Conta conta) {
        return CorretorConta.builder()
                .corretor(corretor)
                .conta(conta)
                .emailProfissional(conta.getEmailResponsavel())
                .build();
    }

}