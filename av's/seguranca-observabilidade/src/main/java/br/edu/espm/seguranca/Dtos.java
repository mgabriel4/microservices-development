package br.edu.espm.seguranca;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
public final class Dtos {
 private Dtos(){}
 public record Credenciais(@NotBlank String username,@NotBlank String senha){}
 public record TrocaSenha(@NotBlank String atual,@NotBlank String nova){}
 public record UsuarioResposta(String username,List<String> roles,boolean bloqueado){}
 public record Mensagem(String mensagem){}
}
