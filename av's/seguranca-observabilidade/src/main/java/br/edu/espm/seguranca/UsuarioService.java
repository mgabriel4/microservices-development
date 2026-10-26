package br.edu.espm.seguranca;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import br.edu.espm.seguranca.Dtos.*;
@Service
public class UsuarioService {
 private final JdbcTemplate jdbc;
 private final JdbcUserDetailsManager manager;
 private final PasswordEncoder encoder;
 private final Metricas metricas;
 UsuarioService(JdbcTemplate jdbc,JdbcUserDetailsManager manager,PasswordEncoder encoder,Metricas metricas){
  this.jdbc=jdbc;this.manager=manager;this.encoder=encoder;this.metricas=metricas;
 }
 private boolean existe(String nome){return jdbc.queryForObject("SELECT COUNT(*) FROM usuarios WHERE username=?",Integer.class,nome)>0;}
 private boolean bloqueado(String nome){return jdbc.queryForObject("SELECT COUNT(*) FROM login_attempts WHERE username=? AND locked=TRUE",Integer.class,nome)>0;}
 @Transactional
 public boolean login(Credenciais cred){
  String nome=cred.username();
  if(bloqueado(nome)){metricas.invalido();return false;}
  boolean correto=existe(nome)&&encoder.matches(cred.senha(),jdbc.queryForObject("SELECT senha FROM usuarios WHERE username=?",String.class,nome));
  if(correto){
   jdbc.update("MERGE INTO login_attempts (username,failed_attempts,locked,last_failed_at,locked_at,updated_at) KEY(username) VALUES (?,0,FALSE,NULL,NULL,CURRENT_TIMESTAMP)",nome);
   metricas.valido();return true;
  }
  metricas.invalido();
  if(jdbc.queryForObject("SELECT COUNT(*) FROM login_attempts WHERE username=?",Integer.class,nome)==0)
   jdbc.update("INSERT INTO login_attempts(username,failed_attempts,locked,last_failed_at,updated_at) VALUES (?,0,FALSE,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)",nome);
  jdbc.update("UPDATE login_attempts SET failed_attempts=failed_attempts+1,last_failed_at=CURRENT_TIMESTAMP,updated_at=CURRENT_TIMESTAMP WHERE username=?",nome);
  jdbc.update("UPDATE login_attempts SET locked=TRUE,locked_at=CURRENT_TIMESTAMP WHERE username=? AND failed_attempts>=2",nome);
  return false;
 }
 @Transactional
 public void cadastrar(Credenciais cred){
  if(existe(cred.username())||manager.userExists(cred.username()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Usuário já cadastrado");
  if(cred.senha().length()<8)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Senha deve conter no mínimo 8 caracteres");
  String hash=encoder.encode(cred.senha());
  manager.createUser(User.withUsername(cred.username()).password(hash).authorities(new SimpleGrantedAuthority("ROLE_USER")).build());
  jdbc.update("INSERT INTO usuarios(username,senha) VALUES (?,?)",cred.username(),hash);
 }
 @Transactional
 public boolean trocarSenha(String nome,TrocaSenha req){
  if(!existe(nome)||bloqueado(nome))return false;
  String atual=jdbc.queryForObject("SELECT senha FROM usuarios WHERE username=?",String.class,nome);
  if(!encoder.matches(req.atual(),atual)||req.nova().length()<8)return false;
  String hash=encoder.encode(req.nova());
  jdbc.update("UPDATE usuarios SET senha=? WHERE username=?",hash,nome);
  jdbc.update("UPDATE users SET password=? WHERE username=?",hash,nome);
  return true;
 }
 @Transactional
 public void desbloquear(String nome){
  if(!existe(nome))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Usuário não encontrado");
  jdbc.update("MERGE INTO login_attempts (username,failed_attempts,locked,last_failed_at,locked_at,updated_at) KEY(username) VALUES (?,0,FALSE,NULL,NULL,CURRENT_TIMESTAMP)",nome);
 }
 public List<UsuarioResposta> listar(){
  return jdbc.query("SELECT u.username, COALESCE(l.locked,FALSE) bloqueado FROM usuarios u LEFT JOIN login_attempts l ON l.username=u.username ORDER BY u.username",
   (rs,i)->new UsuarioResposta(rs.getString("username"),jdbc.queryForList("SELECT authority FROM authorities WHERE username=?",String.class,rs.getString("username")),rs.getBoolean("bloqueado")));
 }
}
