package br.edu.espm.seguranca;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
@Configuration
public class Bootstrap {
 @Bean CommandLineRunner iniciar(JdbcTemplate jdbc,JdbcUserDetailsManager manager,PasswordEncoder encoder,
  @Value("${APP_ADMIN_PASSWORD:}") String adminSenha,@Value("${APP_MAINT_PASSWORD:}") String manutSenha){
  return args->{
   if(!adminSenha.isBlank())registrar(jdbc,manager,encoder,"admin",adminSenha,"ROLE_ADMIN");
   if(!manutSenha.isBlank())registrar(jdbc,manager,encoder,"manutencao",manutSenha,"ROLE_MANUTENCAO");
  };
 }
 private void registrar(JdbcTemplate jdbc,JdbcUserDetailsManager manager,PasswordEncoder encoder,String nome,String senha,String role){
  if(manager.userExists(nome))return;
  String hash=encoder.encode(senha);
  manager.createUser(User.withUsername(nome).password(hash).authorities(new SimpleGrantedAuthority(role)).build());
  jdbc.update("INSERT INTO usuarios(username,senha) VALUES (?,?)",nome,hash);
 }
}
