package br.com.gaby.chamados.ticket;
import jakarta.validation.constraints.*;
public record AbrirChamadoRequest(
    @NotBlank String nomeCliente,
    @NotBlank @Email String email,
    @NotBlank String telefone,
    @NotNull Chamado.Categoria categoria,
    @NotBlank String descricao
) {}
