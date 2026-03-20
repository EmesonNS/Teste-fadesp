package com.fadesp.teste_tecnico.controller;

import com.fadesp.teste_tecnico.domain.enums.StatusPagamento;
import com.fadesp.teste_tecnico.dto.AtualizacaoStatusDTO;
import com.fadesp.teste_tecnico.dto.PagamentoRequestDTO;
import com.fadesp.teste_tecnico.dto.PagamentoResponseDTO;
import com.fadesp.teste_tecnico.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    public ResponseEntity<PagamentoResponseDTO> receberPagamento(@Valid @RequestBody PagamentoRequestDTO dto){
        PagamentoResponseDTO response = pagamentoService.receberPagamento(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/status")
    public ResponseEntity<PagamentoResponseDTO> atualizarStatus(@Valid @RequestBody AtualizacaoStatusDTO dto) {
        PagamentoResponseDTO response = pagamentoService.atualizarStatus(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<PagamentoResponseDTO>> listarPagamentos(
            @RequestParam(required = false) Integer codigoDebito,
            @RequestParam(required = false)  String cpfCnpj,
            @RequestParam(required = false) StatusPagamento status,
            @PageableDefault(size = 10, page = 0) Pageable pageable) {
        Page<PagamentoResponseDTO> page = pagamentoService.listarPagamentos(codigoDebito, cpfCnpj, status, pageable);
        return ResponseEntity.ok(page);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPagamento(@PathVariable Long id) {
        pagamentoService.excluirPagamentoLogicamente(id);
        return ResponseEntity.noContent().build();
    }
}
