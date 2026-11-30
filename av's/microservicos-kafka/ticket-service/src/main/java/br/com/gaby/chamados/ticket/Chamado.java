package br.com.gaby.chamados.ticket;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Chamado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false) public String nomeCliente;
    @Column(nullable = false) public String email;
    @Column(nullable = false) public String telefone;
    @Enumerated(EnumType.STRING) @Column(nullable = false) public Categoria categoria;
    @Column(nullable = false, length = 4000) public String descricao;
    @Enumerated(EnumType.STRING) @Column(nullable = false) public Status status;
    @Column(nullable = false) public Instant dataAbertura;
    public enum Categoria { TECNICO, FINANCEIRO }
    public enum Status { ABERTO, FECHADO }
}
