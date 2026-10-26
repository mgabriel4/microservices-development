package br.edu.espm.seguranca;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
@Component
public class Metricas {
 private final Counter validos;
 private final Counter invalidos;
 Metricas(MeterRegistry registry,JdbcTemplate jdbc){
  validos=Counter.builder("login_validos_total").description("Logins validos desde o inicio da aplicacao").register(registry);
  invalidos=Counter.builder("login_invalidos_total").description("Logins invalidos desde o inicio da aplicacao").register(registry);
  Gauge.builder("usuarios_bloqueados",jdbc,db->db.queryForObject("SELECT COUNT(*) FROM login_attempts WHERE locked = TRUE",Integer.class).doubleValue())
   .description("Quantidade atual de usuarios bloqueados").register(registry);
 }
 public void valido(){validos.increment();}
 public void invalido(){invalidos.increment();}
}
