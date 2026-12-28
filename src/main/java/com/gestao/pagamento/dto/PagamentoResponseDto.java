package com.gestao.pagamento.dto;

import com.gestao.pagamento.domain.Pagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagamentoResponseDto(Long id, BigDecimal valor, LocalDate data) {
}
