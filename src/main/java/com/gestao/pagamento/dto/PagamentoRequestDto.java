package com.gestao.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagamentoRequestDto(BigDecimal valor, LocalDate data){
}
