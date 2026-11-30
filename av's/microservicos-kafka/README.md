# MS-AV-03 — Gerenciamento de chamados com Kafka

Projeto Java 17, Spring Boot 3.5.15, Spring Cloud 2025.0.3, Kafka e H2. Quatro aplicações independentes; cada aplicação de negócio possui seu próprio banco H2 em arquivo. Use o repositório do professor como referência de aula: https://github.com/esensato/ms-2026-02

## Fluxo

```mermaid
flowchart TD
  Cliente --> Ticket["ticket-service :8080"]
  Ticket --> DB1[(H2 ticket)]
  Ticket --> T["Kafka: chamado-tecnico"]
  Ticket --> F["Kafka: chamado-financeiro"]
  T --> Tech["technical-service :8081"]
  F --> Fin["financial-service :8082"]
  Tech --> DB2[(H2 técnico)]
  Fin --> DB3[(H2 financeiro)]
  Config["config-server :8888"] -. configura .-> Ticket
  Config -. configura .-> Tech
  Config -. configura .-> Fin
```

A mensagem Kafka contém **somente** `id`, `nomeCliente` e `descricao`. A chave Kafka é o ID. O consumidor faz inserção idempotente, de modo que uma reentrega não sobrescreve dados preenchidos via PUT. Os campos especializados começam nulos. Cada banco fica em `./data/` do respectivo módulo. O histórico do MS1 registra abertura e envio ao tópico; como não foi solicitado evento de retorno ou endpoint de fechamento, o status fica `ABERTO` e atualizações dos serviços especializados não entram no histórico central.

## Executar

Requisitos: JDK 17+, Maven 3.9+ e Docker (ou Kafka local na porta 9092). Na raiz do projeto:

```bash
docker compose up -d
mvn clean package
mkdir -p ticket-service/data technical-service/data financial-service/data
```

Abra quatro terminais. **Em cada terminal, entre no módulo indicado** e execute:

```bash
cd config-server && mvn spring-boot:run
cd ticket-service && mvn spring-boot:run
cd technical-service && mvn spring-boot:run
cd financial-service && mvn spring-boot:run
```

As linhas acima são comandos separados em terminais diferentes. Inicie `config-server` antes dos demais. Teste as configurações: `curl http://localhost:8888/ticket-service/default`. O import do Config Server é obrigatório: se ele estiver indisponível, os serviços não iniciam. O Kafka deve estar ativo antes do POST. O tópico é criado automaticamente pelo broker se o padrão de auto criação estiver habilitado; em outra instalação, crie `chamado-tecnico` e `chamado-financeiro` manualmente.

## Testar o fluxo

```bash
curl -i -X POST http://localhost:8080/api/chamados \
  -H 'Content-Type: application/json' \
  -d '{"nomeCliente":"Ana Silva","email":"ana@example.com","telefone":"11999999999","categoria":"TECNICO","descricao":"Internet lenta"}'
curl http://localhost:8080/api/chamados
curl http://localhost:8080/api/chamados/1
curl http://localhost:8080/api/chamados/1/historico
curl http://localhost:8081/api/chamados/tecnico/1
curl -X PUT http://localhost:8081/api/chamados/tecnico/1 \
  -H 'Content-Type: application/json' \
  -d '{"tipoConexao":"FIBRA","velocidadeContratada":300,"velocidadeInformada":20,"possuiSinal":true,"enderecoInstalacao":"Rua A, 10","necessitaVisita":true}'
```

Repita o POST com `categoria: FINANCEIRO`, depois consulte `http://localhost:8082/api/chamados/financeiro/2` e atualize com:

```json
{"numeroFatura":"FAT-100","valorFatura":129.90,"dataVencimento":"2026-12-10","dataPagamento":null,"formaPagamento":"PIX"}
```

Listagens: `GET :8081/api/chamados/tecnico` e `GET :8082/api/chamados/financeiro`. No PUT envie os campos especializados; os três campos da mensagem não são editáveis. O PUT substitui os campos especializados, portanto campos omitidos ficam nulos. Mensagens são assíncronas: consulte novamente caso o consumidor ainda não tenha gravado o registro.

## Limites do exercício

Se o Kafka falhar depois de gravar no H2 do ticket-service, o POST retorna 503 com o ID persistido, e a publicação pode não ter ocorrido. Uma solução de produção usaria outbox transacional e reconciliação. Os bancos H2 locais e o Config Server com configuração nativa são apropriados para demonstração, não para distribuição ou alta disponibilidade.
