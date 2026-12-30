package com.gestao.pagamento.controller;

import com.gestao.pagamento.domain.Pagamento;
import com.gestao.pagamento.dto.PagamentoRequestDto;
import com.gestao.pagamento.dto.PagamentoResponseDto;
import com.gestao.pagamento.repository.PagamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {
    private final PagamentoRepository pagamentoRepository;

    public PagamentoController(PagamentoRepository pagamentoRepository) {
        this.pagamentoRepository = pagamentoRepository;
    }

    @GetMapping
    public ResponseEntity<List<PagamentoResponseDto>> buscarPagamentos() throws SQLException {
        List<Pagamento> pagamentos = pagamentoRepository.buscarTodosPagamentos();
        List<PagamentoResponseDto> pagamentoResponseDtos = new ArrayList<>();

        for (Pagamento pagamento : pagamentos) {
            PagamentoResponseDto pagamentoResponseDto = new PagamentoResponseDto(
                    pagamento.getId(),
                    pagamento.getValor(),
                    pagamento.getData());
            pagamentoResponseDtos.add(pagamentoResponseDto);
        }
        return ResponseEntity.ok(pagamentoResponseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResponseDto> listarPagamentoPorId(@PathVariable long id) throws SQLException {
        Optional<Pagamento> pagamento = pagamentoRepository.findByid(id);
        if (pagamento.isPresent()) {
            PagamentoResponseDto pagamentoResponseDto = new PagamentoResponseDto(
                    pagamento.get().getId(),
                    pagamento.get().getValor(),
                    pagamento.get().getData());
            return ResponseEntity.ok(pagamentoResponseDto);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Void> cadastrarPagamento(@RequestBody PagamentoRequestDto pagamentoRequestDto) throws SQLException {
        Pagamento pagamento = new Pagamento(pagamentoRequestDto.valor(), pagamentoRequestDto.data());
        pagamentoRepository.cadastrarPagamento(pagamento);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPagamentoPorId(@PathVariable long id) throws SQLException {
        int linhasRetornadas = pagamentoRepository.deletarPagamento(id);
        if (linhasRetornadas == 1) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
