package com.gestao.pagamento.ui;
import com.gestao.pagamento.domain.Pagamento;
import com.gestao.pagamento.repository.PagamentoRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class PagamentoMenu {
    private Scanner scanner;
    private PagamentoRepository pagamentoRepository;

    public PagamentoMenu(Scanner scanner, PagamentoRepository pagamentoRepository) {
        this.scanner = scanner;
        this.pagamentoRepository = pagamentoRepository;
    }

    public void registrarPagamento() {
        LocalDate dataPagamento;
        try {
            dataPagamento = lerDataPagamento();
        } catch (DateTimeParseException e) {
            System.out.println("Data invalida. Digite no formato de Dia, Mes e Ano");
            return;
        }
        System.out.println("data registrada com sucesso!");

        BigDecimal valorPagamento;
        try {
            valorPagamento = lerValorPagamento();
        } catch (NumberFormatException e) {
            System.out.println("digite um valor sem espaços. Para centavos use ponto");
            return;
        }
        try {
            final Pagamento pagamento = new Pagamento(valorPagamento, dataPagamento);
            pagamentoRepository.cadastrarPagamento(pagamento);
            System.out.println("pagamento realizado com sucesso!");
        } catch (IllegalArgumentException erro) {
            System.out.println(erro.getMessage());
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public boolean vizualizarPagamentos() {
        try {
            List<Pagamento> pagamentosRetornados = pagamentoRepository.buscarTodosPagamentos();
            if (pagamentosRetornados.isEmpty()) {
                System.out.println("ainda não possuem pagamentos registrados");
                return false;
            } else {
                for (Pagamento pagamento : pagamentosRetornados) {
                    System.out.println("id = " + pagamento.getId());
                    System.out.println("data |  " + pagamento.getData());
                    System.out.println("valor: R$ " + pagamento.getValor() + "\n");
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Não foi possivel consultar os pagamentos");
            return false;
        }
    }

    public void removerPagamento() {
        boolean exibiuPagamentos = vizualizarPagamentos();
        if (!exibiuPagamentos){
            return;
        }
        Long idRemover;
        try {
            idRemover = lerIdRemover();
        } catch (InputMismatchException e) {
            scanner.nextLine();
            System.out.println("Letras não são permitidas");
            return;
        }

        try {
            int linhasRetornadas = pagamentoRepository.deletarPagamento(idRemover);
            if (linhasRetornadas == 0) {
                System.out.println("nenhum registro foi deletado. Verifique se o ID digitado é valido");
                return;
            }
            System.out.println("Pagamento de ID: " + idRemover + " removido com sucesso");

        } catch (SQLException e) {
            System.out.println("erro no banco" + e.getMessage());
        }
    }

    private LocalDate lerDataPagamento() {
        System.out.println("Qual a data do pagamento?");
        String dataDiaPagamento = scanner.nextLine();
        return ConversorData.converterTextoParaData(dataDiaPagamento);
    }

    private BigDecimal lerValorPagamento() {
        System.out.println("Qual o valor do pagamento? digite um valor sem espaços. Para centavos use ponto");
        String textoValorPagamento = scanner.nextLine();
        return new BigDecimal(textoValorPagamento);
    }

    private Long lerIdRemover() throws InputMismatchException {
        System.out.println("Digite o ID do pagamento que deseja remover. O ID deve ser inteiro e maior que zero");
        Long idRemover = scanner.nextLong();
        scanner.nextLine();
        return idRemover;
    }

}
