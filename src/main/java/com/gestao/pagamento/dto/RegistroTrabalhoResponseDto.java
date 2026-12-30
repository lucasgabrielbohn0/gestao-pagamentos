package com.gestao.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistroTrabalhoResponseDto(long id, LocalDate data, BigDecimal valor, String descricao) {
}
