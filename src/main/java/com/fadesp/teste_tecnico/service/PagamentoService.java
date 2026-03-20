package com.fadesp.teste_tecnico.service;

import com.fadesp.teste_tecnico.domain.entity.Pagamento;
import com.fadesp.teste_tecnico.domain.enums.MetodoPagamento;
import com.fadesp.teste_tecnico.domain.enums.StatusPagamento;
import com.fadesp.teste_tecnico.dto.AtualizacaoStatusDTO;
import com.fadesp.teste_tecnico.dto.PagamentoRequestDTO;
import com.fadesp.teste_tecnico.dto.PagamentoResponseDTO;
import com.fadesp.teste_tecnico.exception.RegraNegocioException;
import com.fadesp.teste_tecnico.repository.PagamentoRepository;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository) {
        this.pagamentoRepository = pagamentoRepository;
    }

    public Page<PagamentoResponseDTO> listarPagamentos(Integer codigoDebito, String cpfCnpj, StatusPagamento status, Pageable pageable) {
        Pagamento filtro = new Pagamento();
        filtro.setCodigoDebito(codigoDebito);
        filtro.setCpfCnpj(cpfCnpj);
        filtro.setStatus(status);

        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        Example<Pagamento> example = Example.of(filtro, matcher);

        Page<Pagamento> pagamentoPage = pagamentoRepository.findAll(example, pageable);

        return pagamentoPage.map(PagamentoResponseDTO::new);
    }

    @Transactional
    public PagamentoResponseDTO receberPagamento(PagamentoRequestDTO dto) {
        validarDadosPagamento(dto);

        Pagamento pagamento = new Pagamento();
        pagamento.setCodigoDebito(dto.getCodigoDebito());
        pagamento.setCpfCnpj(dto.getCpfCnpj());
        pagamento.setMetodoPagamento(dto.getMetodoPagamento());
        pagamento.setNumeroCartao(dto.getNumeroCartao());
        pagamento.setValor(dto.getValor());

        Pagamento pagamentoSalvo = pagamentoRepository.save(pagamento);
        return new PagamentoResponseDTO(pagamentoSalvo);
    }

    @Transactional
    public PagamentoResponseDTO atualizarStatus(AtualizacaoStatusDTO dto){
        Pagamento pagamento = buscarPagamentoPorId(dto.getId());

        validarTransicaoDeStatus(pagamento.getStatus(), dto.getStatus());

        pagamento.setStatus(dto.getStatus());
        Pagamento pagamentoAtualizado = pagamentoRepository.save(pagamento);

        return new PagamentoResponseDTO(pagamentoAtualizado);
    }

    @Transactional
    public void excluirPagamentoLogicamente(Long id) {
        Pagamento pagamento =  buscarPagamentoPorId(id);

        if (!StatusPagamento.PENDENTE_DE_PROCESSAMENTO.equals(pagamento.getStatus())) {
            throw new RegraNegocioException("Apenas pagamentos com status Pendente de Processamento podem ser excluídos.");
        }

        pagamento.setStatus(StatusPagamento.INATIVO);
        pagamentoRepository.save(pagamento);
    }


    // Métodos Auxiliares
    private Pagamento buscarPagamentoPorId(Long id){
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Pagamento não encontrado."));
    }

    private void validarDadosPagamento(PagamentoRequestDTO dto) {
        boolean isCartao = MetodoPagamento.CARTAO_CREDITO.equals(dto.getMetodoPagamento()) ||
                MetodoPagamento.CARTAO_DEBITO.equals(dto.getMetodoPagamento());

        if (isCartao && (dto.getNumeroCartao() == null || dto.getNumeroCartao().trim().isEmpty())) {
            throw new RegraNegocioException("O número do cartão é obrigatório para pagamentos via cartão de crédito ou débito.");
        }

        if (!isCartao && dto.getNumeroCartao() != null && !dto.getNumeroCartao().trim().isEmpty()) {
            dto.setNumeroCartao(null);
        }
    }

    private void validarTransicaoDeStatus(StatusPagamento statusAtual, StatusPagamento novoStatus) {
        if (StatusPagamento.PROCESSADO_COM_SUCESSO.equals(statusAtual)) {
            throw new RegraNegocioException("Um pagamento processado com sucesso não pode ter seu status alterado.");
        }

        if (StatusPagamento.PROCESSADO_COM_FALHA.equals(statusAtual)) {
            if (!StatusPagamento.PENDENTE_DE_PROCESSAMENTO.equals(novoStatus)) {
                throw new RegraNegocioException("Um pagamento com falha só pode retornar para o status Pendente de Processamento.");
            }
        }

        if (StatusPagamento.PENDENTE_DE_PROCESSAMENTO.equals(statusAtual)) {
            if (!StatusPagamento.PROCESSADO_COM_SUCESSO.equals(novoStatus) &&
                !StatusPagamento.PROCESSADO_COM_FALHA.equals(novoStatus) &&
                !StatusPagamento.INATIVO.equals(novoStatus)) {
                throw new RegraNegocioException("Um pagamento pendente só pode ser alterado para Sucesso, Falha ou Inativo.");
            }
        }

        if (StatusPagamento.INATIVO.equals(statusAtual)) {
            throw new RegraNegocioException("Um pagamento Inativo não pode ter seu status alterado.");
        }
    }
}
