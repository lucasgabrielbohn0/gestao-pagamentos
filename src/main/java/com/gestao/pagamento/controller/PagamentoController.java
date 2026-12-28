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

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {
    private final PagamentoRepository pagamentoRepository;

    public PagamentoController(PagamentoRepository pagamentoRepository) {
        this.pagamentoRepository = pagamentoRepository;
    }

    @GetMapping
    public ResponseEntity<List<PagamentoResponseDto>> buscarPagamento() throws SQLException {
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

    @PostMapping
    public ResponseEntity<Void> CadastrarPagamento(@RequestBody PagamentoRequestDto clienteRequestDto) throws SQLException {
        Pagamento pagamento = new Pagamento(clienteRequestDto.valor(), clienteRequestDto.data());
        pagamentoRepository.cadastrarPagamento(pagamento);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
