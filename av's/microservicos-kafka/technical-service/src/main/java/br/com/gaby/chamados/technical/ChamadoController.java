package br.com.gaby.chamados.technical;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/chamados/tecnico")
public class ChamadoController {
    private final ChamadoTecnicoRepository repository;
    public ChamadoController(ChamadoTecnicoRepository repository) { this.repository = repository; }
    @GetMapping public List<ChamadoTecnico> listar() { return repository.findAll(); }
    @GetMapping("/{id}") public ChamadoTecnico consultar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Chamado não encontrado"));
    }
    @PutMapping("/{id}") public ChamadoTecnico atualizar(@PathVariable Long id, @RequestBody AtualizarRequest request) {
        ChamadoTecnico c = consultar(id);
        c.tipoConexao = request.tipoConexao();
        c.velocidadeContratada = request.velocidadeContratada();
        c.velocidadeInformada = request.velocidadeInformada();
        c.possuiSinal = request.possuiSinal();
        c.enderecoInstalacao = request.enderecoInstalacao();
        c.necessitaVisita = request.necessitaVisita();
        return repository.save(c);
    }
}
