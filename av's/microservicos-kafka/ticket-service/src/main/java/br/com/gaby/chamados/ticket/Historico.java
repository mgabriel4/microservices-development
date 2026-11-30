package br.com.gaby.chamados.ticket;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Historico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false) public Long chamadoId;
    @Column(nullable = false) public Instant dataEvento;
    @Column(nullable = false) public String evento;
    protected Historico() {}
    public Historico(Long chamadoId, String evento) {
        this.chamadoId = chamadoId; this.evento = evento; this.dataEvento = Instant.now();
    }
}
