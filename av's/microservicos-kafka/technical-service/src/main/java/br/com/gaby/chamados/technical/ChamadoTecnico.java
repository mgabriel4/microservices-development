package br.com.gaby.chamados.technical;
import jakarta.persistence.*;

@Entity
public class ChamadoTecnico {
    @Id public Long id;
    @Column(nullable = false) public String nomeCliente;
    @Column(nullable = false, length = 4000) public String descricao;
    @Enumerated(EnumType.STRING) public TipoConexao tipoConexao;
    public Integer velocidadeContratada;
    public Integer velocidadeInformada;
    public Boolean possuiSinal;
    public String enderecoInstalacao;
    public Boolean necessitaVisita;
    public enum TipoConexao { FIBRA, RADIO, CABO }
}
