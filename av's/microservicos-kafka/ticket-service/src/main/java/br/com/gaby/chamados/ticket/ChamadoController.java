package br.com.gaby.chamados.ticket;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {
    private final ChamadoRepository chamados;
    private final HistoricoRepository historico;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;
    public ChamadoController(ChamadoRepository chamados, HistoricoRepository historico,
                             KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.chamados = chamados; this.historico = historico; this.kafka = kafka; this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<Chamado> abrir(@Valid @RequestBody AbrirChamadoRequest request) {
        Chamado c = new Chamado();
        c.nomeCliente = request.nomeCliente(); c.email = request.email();
        c.telefone = request.telefone(); c.categoria = request.categoria();
        c.descricao = request.descricao(); c.status = Chamado.Status.ABERTO;
        c.dataAbertura = java.time.Instant.now();
        c = chamados.save(c);
        historico.save(new Historico(c.id, "CHAMADO_ABERTO"));
        String topic = c.categoria == Chamado.Categoria.TECNICO ? "chamado-tecnico" : "chamado-financeiro";
        try {
            String json = mapper.writeValueAsString(new ChamadoEvent(c.id, c.nomeCliente, c.descricao));
            kafka.send(topic, c.id.toString(), json).get(10, TimeUnit.SECONDS);
        } catch (JsonProcessingException ex) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "Falha ao serializar chamado", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(SERVICE_UNAVAILABLE,
                    "Chamado salvo com ID " + c.id + ", mas ainda não enviado ao Kafka", ex);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException ex) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE,
                    "Chamado salvo com ID " + c.id + ", mas envio ao Kafka não foi confirmado", ex);
        }
        historico.save(new Historico(c.id, "ENVIADO_" + c.categoria));
        return ResponseEntity.created(URI.create("/api/chamados/" + c.id)).body(c);
    }

    @GetMapping("/{id}")
    public Chamado consultar(@PathVariable Long id) {
        return chamados.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Chamado não encontrado"));
    }
    @GetMapping public List<Chamado> listar() { return chamados.findAll(); }
    @GetMapping("/{id}/historico")
    public List<Historico> historico(@PathVariable Long id) {
        consultar(id);
        return historico.findByChamadoIdOrderByDataEventoAsc(id);
    }
}
