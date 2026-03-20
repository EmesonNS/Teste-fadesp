package com.fadesp.teste_tecnico.controller;

import com.fadesp.teste_tecnico.domain.enums.MetodoPagamento;
import com.fadesp.teste_tecnico.domain.enums.StatusPagamento;
import com.fadesp.teste_tecnico.dto.AtualizacaoStatusDTO;
import com.fadesp.teste_tecnico.dto.PagamentoRequestDTO;
import com.fadesp.teste_tecnico.dto.PagamentoResponseDTO;
import com.fadesp.teste_tecnico.exception.RegraNegocioException;
import com.fadesp.teste_tecnico.service.PagamentoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PagamentoController.class)
public class PagamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PagamentoService pagamentoService;

    private PagamentoResponseDTO responseBase;

    @BeforeEach
    void setUp() {
        responseBase = new PagamentoResponseDTO();
        responseBase.setId(1L);
        responseBase.setCodigoDebito(1001);
        responseBase.setCpfCnpj("12345678909");
        responseBase.setMetodoPagamento(MetodoPagamento.PIX);
        responseBase.setValor(new BigDecimal("150.00"));
        responseBase.setStatus(StatusPagamento.PENDENTE_DE_PROCESSAMENTO);
    }

    // TESTES POST /api/pagamentos
    @Test
    void deveRetornar201AoCriarPagamentoValido() throws Exception {
        PagamentoRequestDTO request = new PagamentoRequestDTO(1001, "12345678909", MetodoPagamento.PIX, null, new BigDecimal("150.00"));

        when(pagamentoService.receberPagamento(any(PagamentoRequestDTO.class))).thenReturn(responseBase);

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("PENDENTE_DE_PROCESSAMENTO"));
    }

    @Test
    void deveRetornar400AoCriarPagamentoComDadosAusentes() throws Exception {
        PagamentoRequestDTO request = new PagamentoRequestDTO(null, "", MetodoPagamento.PIX, null, new BigDecimal("150.00"));

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigoDebito").exists())
                .andExpect(jsonPath("$.cpfCnpj").exists());

        verify(pagamentoService, never()).receberPagamento(any());
    }

    @Test
    void deveRetornar422AoCriarPagamentoViolandoRegraNegocio() throws Exception {
        PagamentoRequestDTO request = new PagamentoRequestDTO(1001, "12345678909", MetodoPagamento.CARTAO_CREDITO, null, new BigDecimal("150.00"));

        when(pagamentoService.receberPagamento(any(PagamentoRequestDTO.class)))
                .thenThrow(new RegraNegocioException("O número do cartão é obrigatório para pagamentos via cartão de crédito ou débito."));

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").value("O número do cartão é obrigatório para pagamentos via cartão de crédito ou débito."));
    }

    // TESTES PATCH /api/pagamentos/status
    @Test
    void deveRetornar200AoAtualizarStatusValido() throws Exception {
        AtualizacaoStatusDTO request = new AtualizacaoStatusDTO(1L, StatusPagamento.PROCESSADO_COM_SUCESSO);
        responseBase.setStatus(StatusPagamento.PROCESSADO_COM_SUCESSO);

        when(pagamentoService.atualizarStatus(any(AtualizacaoStatusDTO.class))).thenReturn(responseBase);

        mockMvc.perform(patch("/api/pagamentos/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSADO_COM_SUCESSO"));
    }

    @Test
    void deveRetornar422AoAtualizarStatusInvalido() throws Exception {
        AtualizacaoStatusDTO request = new AtualizacaoStatusDTO(1L, StatusPagamento.PENDENTE_DE_PROCESSAMENTO);

        when(pagamentoService.atualizarStatus(any(AtualizacaoStatusDTO.class)))
                .thenThrow(new RegraNegocioException("Um pagamento processado com sucesso não pode ter seu status alterado."));

        mockMvc.perform(patch("/api/pagamentos/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").exists());
    }

    // TESTES GET /api/pagamentos
    @Test
    void deveRetornar200AoListarPagamentos() throws Exception {
        Page<PagamentoResponseDTO> pagina = new PageImpl<>(Collections.singletonList(responseBase));

        when(pagamentoService.listarPagamentos(isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(pagina);

        mockMvc.perform(get("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L));
    }

    // TESTES DELETE /api/pagamentos/{id}
    @Test
    void deveRetornar204AoExcluirPagamentoValido() throws Exception {
        doNothing().when(pagamentoService).excluirPagamentoLogicamente(1L);

        mockMvc.perform(delete("/api/pagamentos/1"))
                .andExpect(status().isNoContent());

        verify(pagamentoService, times(1)).excluirPagamentoLogicamente(1L);
    }

    @Test
    void deveRetornar422AoTentarExcluirPagamentoJaProcessado() throws Exception {
        doThrow(new RegraNegocioException("Apenas pagamentos com status Pendente de Processamento podem ser excluídos."))
                .when(pagamentoService).excluirPagamentoLogicamente(1L);

        mockMvc.perform(delete("/api/pagamentos/1"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").exists());
    }
}
