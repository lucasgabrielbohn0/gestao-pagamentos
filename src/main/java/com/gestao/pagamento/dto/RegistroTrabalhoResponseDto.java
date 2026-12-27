package com.gestao.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistroTrabalhoResponseDto(LocalDate date, BigDecimal valor, String descricao) {
}
