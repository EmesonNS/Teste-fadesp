package com.fadesp.teste_tecnico.dto;

import com.fadesp.teste_tecnico.domain.enums.StatusPagamento;
import jakarta.validation.constraints.NotNull;

public class AtualizacaoStatusDTO {

    @NotNull(message = "O ID do pagamento é obrigatório.")
    private Long id;

    @NotNull(message = "O novo status é obrigatório.")
    private StatusPagamento status;

    public AtualizacaoStatusDTO() {
    }

    public AtualizacaoStatusDTO(Long id, StatusPagamento status) {
        this.id = id;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public StatusPagamento getStatus() { return status; }
    public void setStatus(StatusPagamento status) { this.status = status; }

}
