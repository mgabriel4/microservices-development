package br.com.gaby.chamados.financial;
import java.math.BigDecimal;
import java.time.LocalDate;
public record AtualizarRequest(
    String numeroFatura,
    BigDecimal valorFatura,
    LocalDate dataVencimento,
    LocalDate dataPagamento,
    ChamadoFinanceiro.FormaPagamento formaPagamento
) {}
