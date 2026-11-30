package br.com.gaby.chamados.financial;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/chamados/financeiro")
public class ChamadoController {
    private final ChamadoFinanceiroRepository repository;
    public ChamadoController(ChamadoFinanceiroRepository repository) { this.repository = repository; }
    @GetMapping public List<ChamadoFinanceiro> listar() { return repository.findAll(); }
    @GetMapping("/{id}") public ChamadoFinanceiro consultar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Chamado não encontrado"));
    }
    @PutMapping("/{id}") public ChamadoFinanceiro atualizar(@PathVariable Long id, @RequestBody AtualizarRequest request) {
        ChamadoFinanceiro c = consultar(id);
        c.numeroFatura = request.numeroFatura();
        c.valorFatura = request.valorFatura();
        c.dataVencimento = request.dataVencimento();
        c.dataPagamento = request.dataPagamento();
        c.formaPagamento = request.formaPagamento();
        return repository.save(c);
    }
}
