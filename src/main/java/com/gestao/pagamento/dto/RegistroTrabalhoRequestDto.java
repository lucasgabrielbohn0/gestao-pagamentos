package com.gestao.pagamento.dto;

import com.gestao.pagamento.domain.PeriodoTrabalho;

import java.time.LocalDate;

public record RegistroTrabalhoRequestDto(LocalDate data, String descricao, PeriodoTrabalho periodo) {
}
