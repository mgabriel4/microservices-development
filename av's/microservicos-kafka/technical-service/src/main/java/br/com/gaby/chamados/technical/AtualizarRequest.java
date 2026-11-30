package br.com.gaby.chamados.technical;

public record AtualizarRequest(
    ChamadoTecnico.TipoConexao tipoConexao,
    Integer velocidadeContratada,
    Integer velocidadeInformada,
    Boolean possuiSinal,
    String enderecoInstalacao,
    Boolean necessitaVisita
) {}
