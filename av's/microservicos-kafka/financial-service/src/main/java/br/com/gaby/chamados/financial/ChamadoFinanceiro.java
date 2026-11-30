package br.com.gaby.chamados.financial;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
public class ChamadoFinanceiro {
    @Id public Long id;
    @Column(nullable = false) public String nomeCliente;
    @Column(nullable = false, length = 4000) public String descricao;
    public String numeroFatura;
    public BigDecimal valorFatura;
    public LocalDate dataVencimento;
    public LocalDate dataPagamento;
    @Enumerated(EnumType.STRING) public FormaPagamento formaPagamento;
    public enum FormaPagamento { PIX, BOLETO, CARTAO }
}
