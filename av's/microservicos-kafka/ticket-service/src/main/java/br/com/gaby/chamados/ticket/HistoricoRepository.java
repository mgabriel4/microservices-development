package br.com.gaby.chamados.ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HistoricoRepository extends JpaRepository<Historico, Long> {
    List<Historico> findByChamadoIdOrderByDataEventoAsc(Long chamadoId);
}
