package com.fadesp.teste_tecnico.service;

import com.fadesp.teste_tecnico.domain.entity.Pagamento;
import com.fadesp.teste_tecnico.domain.enums.MetodoPagamento;
import com.fadesp.teste_tecnico.domain.enums.StatusPagamento;
import com.fadesp.teste_tecnico.dto.AtualizacaoStatusDTO;
import com.fadesp.teste_tecnico.dto.PagamentoRequestDTO;
import com.fadesp.teste_tecnico.dto.PagamentoResponseDTO;
import com.fadesp.teste_tecnico.exception.RegraNegocioException;
import com.fadesp.teste_tecnico.repository.PagamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository pagamentoRepository;

    @InjectMocks
    private PagamentoService pagamentoService;

    private Pagamento pagamentoPendente;

    @BeforeEach
    void setUp() {
        pagamentoPendente = new Pagamento();
        pagamentoPendente.setId(1L);
        pagamentoPendente.setCodigoDebito(1001);
        pagamentoPendente.setCpfCnpj("12345678909");
        pagamentoPendente.setMetodoPagamento(MetodoPagamento.PIX);
        pagamentoPendente.setValor(new BigDecimal("150.00"));
        pagamentoPendente.setStatus(StatusPagamento.PENDENTE_DE_PROCESSAMENTO);
    }

    @Test
    void deveReceberPagamentoComSucesso() {
        PagamentoRequestDTO dto = new PagamentoRequestDTO(1001, "12345678909", MetodoPagamento.PIX, null, new BigDecimal("150.00"));
        when(pagamentoRepository.save(any(Pagamento.class))).thenReturn(pagamentoPendente);

        PagamentoResponseDTO response = pagamentoService.receberPagamento(dto);

        assertNotNull(response);
        assertEquals(StatusPagamento.PENDENTE_DE_PROCESSAMENTO, response.getStatus());
        verify(pagamentoRepository, times(1)).save(any(Pagamento.class));
    }

    @Test
    void deveLancarExcecaoAoReceberCartaoCreditoSemNumero() {
        PagamentoRequestDTO dto = new PagamentoRequestDTO(1002, "12345678909", MetodoPagamento.CARTAO_CREDITO, "", new BigDecimal("300.00"));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            pagamentoService.receberPagamento(dto);
        });

        assertEquals("O número do cartão é obrigatório para pagamentos via cartão de crédito ou débito.", exception.getMessage());
        verify(pagamentoRepository, never()).save(any(Pagamento.class));
    }

    @Test
    void deveAtualizarStatusParaProcessadoComSucesso() {
        AtualizacaoStatusDTO dto = new AtualizacaoStatusDTO(1L, StatusPagamento.PROCESSADO_COM_SUCESSO);
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoPendente));

        Pagamento pagamentoAtualizado = new Pagamento();
        pagamentoAtualizado.setId(1L);
        pagamentoAtualizado.setStatus(StatusPagamento.PROCESSADO_COM_SUCESSO);

        when(pagamentoRepository.save(any(Pagamento.class))).thenReturn(pagamentoAtualizado);

        PagamentoResponseDTO response = pagamentoService.atualizarStatus(dto);

        assertEquals(StatusPagamento.PROCESSADO_COM_SUCESSO, response.getStatus());
    }

    @Test
    void deveLancarExcecaoAoAtualizarPagamentoJaProcessadoComSucesso() {
        pagamentoPendente.setStatus(StatusPagamento.PROCESSADO_COM_SUCESSO);
        AtualizacaoStatusDTO dto = new AtualizacaoStatusDTO(1L, StatusPagamento.PROCESSADO_COM_FALHA);

        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoPendente));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            pagamentoService.atualizarStatus(dto);
        });

        assertEquals("Um pagamento processado com sucesso não pode ter seu status alterado.", exception.getMessage());
        verify(pagamentoRepository, never()).save(any(Pagamento.class));
    }

    @Test
    void deveExcluirPagamentoLogicamenteComSucesso() {
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoPendente));

        pagamentoService.excluirPagamentoLogicamente(1L);

        assertEquals(StatusPagamento.INATIVO, pagamentoPendente.getStatus());
        verify(pagamentoRepository, times(1)).save(pagamentoPendente);
    }

    @Test
    void deveLancarExcecaoAoBuscarPagamentoInexistente() {
        AtualizacaoStatusDTO dto = new AtualizacaoStatusDTO(99L, StatusPagamento.PROCESSADO_COM_SUCESSO);
        when(pagamentoRepository.findById(99L)).thenReturn(Optional.empty());

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            pagamentoService.atualizarStatus(dto);
        });

        assertEquals("Pagamento não encontrado.", exception.getMessage());
        verify(pagamentoRepository, never()).save(any(Pagamento.class));
    }

    @Test
    void deveLancarExcecaoAoAtualizarPagamentoComFalhaParaSucesso() {
        pagamentoPendente.setStatus(StatusPagamento.PROCESSADO_COM_FALHA);
        AtualizacaoStatusDTO dto = new AtualizacaoStatusDTO(1L, StatusPagamento.PROCESSADO_COM_SUCESSO);

        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoPendente));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            pagamentoService.atualizarStatus(dto);
        });

        assertEquals("Um pagamento com falha só pode retornar para o status Pendente de Processamento.", exception.getMessage());
        verify(pagamentoRepository, never()).save(any(Pagamento.class));
    }

    @Test
    void deveLancarExcecaoAoTentarExcluirPagamentoNaoPendente() {
        pagamentoPendente.setStatus(StatusPagamento.PROCESSADO_COM_SUCESSO);

        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoPendente));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            pagamentoService.excluirPagamentoLogicamente(1L);
        });

        assertEquals("Apenas pagamentos com status Pendente de Processamento podem ser excluídos.", exception.getMessage());
        verify(pagamentoRepository, never()).save(any(Pagamento.class));
    }
}
