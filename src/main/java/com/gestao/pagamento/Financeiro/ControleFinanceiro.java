package com.gestao.pagamento.Financeiro;

import com.gestao.pagamento.repository.PagamentoRepository;
import com.gestao.pagamento.repository.RegistroTrabalhoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.SQLException;
@Service
public class ControleFinanceiro {
    private PagamentoRepository pagamentoRepository;
    private RegistroTrabalhoRepository registroTrabalhoRepository;

    public ControleFinanceiro(PagamentoRepository pagamentoRepository, RegistroTrabalhoRepository registroTrabalhoRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.registroTrabalhoRepository = registroTrabalhoRepository;
    }

    public BigDecimal calcularSaldoAReceber() throws SQLException {
        BigDecimal totalTrabalhos = registroTrabalhoRepository.somaTrabalhosRegistrados();
        BigDecimal totalPagamentos = pagamentoRepository.somaPagamentos();
        BigDecimal novoSaldoAReceber = totalTrabalhos.subtract(totalPagamentos);
        return novoSaldoAReceber;
    }
}
