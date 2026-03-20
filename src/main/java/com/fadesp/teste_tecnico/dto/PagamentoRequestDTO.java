package com.fadesp.teste_tecnico.dto;

import com.fadesp.teste_tecnico.domain.enums.MetodoPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class PagamentoRequestDTO {

    @NotNull(message = "O código do débito é obrigatório.")
    private Integer codigoDebito;

    @NotBlank(message = "O CPF ou CNPJ do pagador é obrigatório.")
    private String cpfCnpj;

    @NotNull(message = "O método de pagamento é obrigatório.")
    private MetodoPagamento metodoPagamento;

    private String numeroCartao;


    @NotNull(message = "O valor do pagamento é obrigatório.")
    @Positive(message = "O valor do pagamento deve ser maior que zero.")
    private BigDecimal valor;

    public PagamentoRequestDTO() {
    }

    public PagamentoRequestDTO(Integer codigoDebito, String cpfCnpj, MetodoPagamento metodoPagamento, String numeroCartao, BigDecimal valor) {
        this.codigoDebito = codigoDebito;
        this.cpfCnpj = cpfCnpj;
        this.metodoPagamento = metodoPagamento;
        this.numeroCartao = numeroCartao;
        this.valor = valor;
    }

    // Getters and Setters
    public Integer getCodigoDebito() { return codigoDebito; }
    public void setCodigoDebito(Integer codigoDebito) { this.codigoDebito = codigoDebito; }
    public String getCpfCnpj() { return cpfCnpj; }
    public void setCpfCnpj(String cpfCnpj) { this.cpfCnpj = cpfCnpj; }
    public MetodoPagamento getMetodoPagamento() { return metodoPagamento; }
    public void setMetodoPagamento(MetodoPagamento metodoPagamento) { this.metodoPagamento = metodoPagamento; }
    public String getNumeroCartao() { return numeroCartao; }
    public void setNumeroCartao(String numeroCartao) { this.numeroCartao = numeroCartao; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

}
