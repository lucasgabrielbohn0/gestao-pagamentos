package com.gestao.pagamento.controller;
import com.gestao.pagamento.Financeiro.ControleFinanceiro;
import com.gestao.pagamento.dto.SaldoResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.sql.SQLException;

@RestController
public class FinanceiroController {
    private final ControleFinanceiro controleFinanceiro;

    public FinanceiroController(ControleFinanceiro controleFinanceiro){
        this.controleFinanceiro = controleFinanceiro;
    }

    @GetMapping("/saldo")
    public ResponseEntity<SaldoResponseDto> buscarSaldo() throws SQLException {
        BigDecimal saldo = controleFinanceiro.calcularSaldoAReceber();
        SaldoResponseDto saldoAReceberResponseDto = new SaldoResponseDto(saldo);
        return ResponseEntity.ok(saldoAReceberResponseDto);
    }
}
