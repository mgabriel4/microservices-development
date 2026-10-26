package br.edu.espm.seguranca;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import br.edu.espm.seguranca.Dtos.*;
@RestController
public class UsuarioController {
 private final UsuarioService service;
 UsuarioController(UsuarioService service){this.service=service;}
 @Operation(summary="Login público",description="Retorna 200 se as credenciais forem válidas; 401 caso contrário. A segunda falha bloqueia o usuário.")
 @ApiResponse(responseCode="200",description="Autenticado") @ApiResponse(responseCode="401",description="Credenciais incorretas ou conta bloqueada")
 @PostMapping("/login") public ResponseEntity<Mensagem> login(@Valid @RequestBody Credenciais req){
  return service.login(req)?ResponseEntity.ok(new Mensagem("Login válido")):ResponseEntity.status(401).body(new Mensagem("Credenciais inválidas ou conta bloqueada"));
 }
 @Operation(summary="Trocar senha (público)")
 @PutMapping("/trocarsenha/{userid}") public ResponseEntity<Mensagem> trocar(@PathVariable String userid,@Valid @RequestBody TrocaSenha req){
  return service.trocarSenha(userid,req)?ResponseEntity.ok(new Mensagem("Senha alterada")):ResponseEntity.status(401).body(new Mensagem("Não foi possível alterar a senha"));
 }
 @Operation(summary="Cadastrar usuário (ROLE_MANUTENCAO)")
 @PostMapping("/") public ResponseEntity<Mensagem> criar(@Valid @RequestBody Credenciais req){service.cadastrar(req);return ResponseEntity.status(201).body(new Mensagem("Usuário cadastrado"));}
 @Operation(summary="Desbloquear usuário (ROLE_ADMIN)")
 @PutMapping("/unlock/{userid}") public ResponseEntity<Mensagem> unlock(@PathVariable String userid){service.desbloquear(userid);return ResponseEntity.ok(new Mensagem("Usuário desbloqueado"));}
 @Operation(summary="Listar usuários sem expor senhas (ROLE_MANUTENCAO)")
 @GetMapping("/") public List<UsuarioResposta> listar(){return service.listar();}
}
