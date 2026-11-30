package br.com.gaby.chamados.financial;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ChamadoConsumer {
    private final ChamadoFinanceiroRepository repository;
    private final ObjectMapper mapper;
    public ChamadoConsumer(ChamadoFinanceiroRepository repository, ObjectMapper mapper) {
        this.repository = repository; this.mapper = mapper;
    }
    @KafkaListener(topics = "chamado-financeiro")
    public void receber(String json) throws Exception {
        ChamadoEvent event = mapper.readValue(json, ChamadoEvent.class);
        if (event.id() == null || event.nomeCliente() == null || event.descricao() == null)
            throw new IllegalArgumentException("Evento incompleto");
        if (repository.existsById(event.id())) return; // reentrega do Kafka não apaga enriquecimento
        ChamadoFinanceiro c = new ChamadoFinanceiro();
        c.id = event.id(); c.nomeCliente = event.nomeCliente(); c.descricao = event.descricao();
        repository.save(c);
    }
}
