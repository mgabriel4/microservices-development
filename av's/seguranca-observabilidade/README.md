# MS-AV-02 — Segurança e Observabilidade

Projeto acadêmico Spring Boot (Java 21) para controle de usuários com autenticação JDBC, bloqueio após a segunda falha, Swagger, métricas Micrometer e Grafana.

## Pré-requisitos

- Java 21 e Maven 3.9+ (ou criar Maven Wrapper com `mvn -N wrapper:wrapper`)
- Docker com Docker Compose (para Prometheus e Grafana)

## Como executar no Linux/Kubuntu

```bash
mkdir -p data
export APP_ADMIN_PASSWORD='UmaSenhaAdminForte123!'
export APP_MAINT_PASSWORD='UmaSenhaManutForte123!'
mvn spring-boot:run
```

Em outro terminal, dentro da raiz do projeto:

```bash
docker compose up -d
```

Endereços: API http://localhost:8080 , Swagger http://localhost:8080/swagger-ui.html , métricas http://localhost:8080/actuator/prometheus , Prometheus http://localhost:9090 , Grafana http://localhost:3000 (login local admin/admin, **trocar após primeiro acesso**).

O Grafana carrega automaticamente o dashboard `MS-AV-02 | Segurança e Observabilidade`, disponibilizado em `grafana/dashboard.json`. Após gerar tráfego, abra o dashboard e obtenha um print de tela real. Salve a imagem em `evidencias/dashboard-grafana.png` antes de enviar ao GitHub.

## Endpoints

| Verbo | Rota | Permissão | Resposta |
|---|---|---|---|
| POST | `/login` | Pública | 200 ou 401 |
| PUT | `/trocarsenha/{userid}` | Pública, exige senha atual | 200 ou 401 |
| POST | `/` | ROLE_MANUTENCAO | 201, 400 ou 409 |
| PUT | `/unlock/{userid}` | ROLE_ADMIN | 200 ou 404 |
| GET | `/` | ROLE_MANUTENCAO | 200 JSON |

Para operações protegidas, usar autenticação Basic. Login no endpoint público não cria sessão nem emite token; as rotas protegidas validam usuário/senha pelo Spring Security. Esse mecanismo é suficiente para a avaliação local, mas não é o desenho indicado para autenticação moderna de um sistema produtivo.

## Testes no terminal

```bash
# Login com usuário válido
curl -i -X POST http://localhost:8080/login -H 'Content-Type: application/json' -d '{"username":"admin","senha":"UmaSenhaAdminForte123!"}'

# Cadastrar usuário (manutenção)
curl -i -u 'manutencao:UmaSenhaManutForte123!' -X POST http://localhost:8080/ -H 'Content-Type: application/json' -d '{"username":"teste","senha":"SenhaTeste123!"}'

# Listar (manutenção)
curl -i -u 'manutencao:UmaSenhaManutForte123!' http://localhost:8080/

# Duas tentativas erradas bloqueiam a conta teste
curl -i -X POST http://localhost:8080/login -H 'Content-Type: application/json' -d '{"username":"teste","senha":"errada"}'
curl -i -X POST http://localhost:8080/login -H 'Content-Type: application/json' -d '{"username":"teste","senha":"errada"}'

# Desbloqueio (admin)
curl -i -u 'admin:UmaSenhaAdminForte123!' -X PUT http://localhost:8080/unlock/teste

# Trocar senha pública (exige a atual)
curl -i -X PUT http://localhost:8080/trocarsenha/teste -H 'Content-Type: application/json' -d '{"atual":"SenhaTeste123!","nova":"SenhaNovaTeste123!"}'
```

## SQL e segurança

O enunciado tinha uma vírgula extra em `login_attempts` e `senha VARCHAR(10)` curta demais para BCrypt. O arquivo `src/main/resources/schema.sql` corrige esses pontos. A tabela `usuarios` é consultada pelo endpoint de login e guarda apenas o hash da senha; `users` e `authorities` são usadas pelo `JdbcUserDetailsManager` para Basic Auth e roles. Cadastro e troca de senha sincronizam os hashes nas duas tabelas. As senhas não são exibidas nos endpoints de listagem.

Observação: os contadores Prometheus somam logins desde a última inicialização da API; bloqueados é um gauge consultado diretamente ao H2 e, portanto, persiste com o banco local. `login_attempts` mantém as falhas e estado de bloqueio, mas **não** substitui um histórico detalhado de eventos. A lógica do exercício considera bloqueio com `failed_attempts >= 2`.

## Entrega

1. Execute API e Compose, verifique `http://localhost:9090/targets` (target UP).
2. Teste os endpoints, confira as métricas no Grafana.
3. Tire **seu próprio print real** e salve em `evidencias/dashboard-grafana.png`.
4. No Grafana: dashboard > Share > Export (opção JSON) se precisar de nova exportação. O JSON provisionado já está no repositório.
5. `git init && git add . && git commit -m "Implementa MS-AV-02"` e publique um repositório **público** no GitHub. Não publique `.env`, senhas reais ou pasta `data/`.

## Limitações acadêmicas

- Este projeto usa Basic Auth e deixa endpoints de mudança de senha públicos por exigência da atividade, mas exige a senha atual. Em produção, utilize TLS, sessão/token com revogação, proteção contra brute force distribuído e fluxo de recuperação de conta com token.
- O bloqueio vale para `/login`; o Basic Auth padrão usado nos endpoints protegidos não atualiza `login_attempts` e não aplica automaticamente o bloqueio da tabela. Para uma política unificada em produção, customizar o provedor de autenticação/filtro.
- Em múltiplas instâncias simultâneas, o contador de tentativas precisaria de controle de concorrência/transações mais forte e os contadores deveriam ser agregados por instância no Prometheus.
