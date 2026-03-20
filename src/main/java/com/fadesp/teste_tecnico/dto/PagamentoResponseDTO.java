package com.fadesp.teste_tecnico.dto;

import com.fadesp.teste_tecnico.domain.entity.Pagamento;
import com.fadesp.teste_tecnico.domain.enums.MetodoPagamento;
import com.fadesp.teste_tecnico.domain.enums.StatusPagamento;

import java.math.BigDecimal;

public class PagamentoResponseDTO {

    private Long id;
    private Integer codigoDebito;
    private String cpfCnpj;
    private MetodoPagamento metodoPagamento;
    private String numeroCartao;
    private BigDecimal valor;
    private StatusPagamento status;

    public PagamentoResponseDTO(){
    }

    public PagamentoResponseDTO(Pagamento pagamento){
        this.id = pagamento.getId();
        this.codigoDebito = pagamento.getCodigoDebito();
        this.cpfCnpj = pagamento.getCpfCnpj();
        this.metodoPagamento = pagamento.getMetodoPagamento();
        this.numeroCartao = pagamento.getNumeroCartao();
        this.valor = pagamento.getValor();
        this.status = pagamento.getStatus();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public StatusPagamento getStatus() { return status; }
    public void setStatus(StatusPagamento status) { this.status = status; }
}
