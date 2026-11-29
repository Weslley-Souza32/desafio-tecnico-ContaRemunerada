# Conta Remunerada

Aplicação full stack desenvolvida para o desafio técnico da **Novo Tempo**, que simula uma conta bancária remunerada com depósitos, saques, consulta de saldo, extrato e crédito diário de juros compostos.

O projeto é composto por uma API REST desenvolvida em **Java 25 e Spring Boot 4**, uma interface web em **React com TypeScript** e um banco de dados **PostgreSQL**.

As regras financeiras são executadas exclusivamente no backend, garantindo que o saldo corresponda à soma dos lançamentos e que os juros sejam creditados no máximo uma vez por conta e data de fechamento.

A aplicação pode ser executada integralmente utilizando Docker Compose.

## Funcionalidades implementadas

- Abertura de contas com número gerado automaticamente.
- Autenticação com JWT e proteção dos endpoints por conta.
- Consulta de saldo e extrato paginado.
- Depósitos e saques com validação de valores e saldo insuficiente.
- Prevenção de envios duplicados pela interface.
- Atualização de saldo e extrato após movimentações e por solicitação do cliente.
- Configuração e consulta da taxa diária de remuneração.
- Processamento de fechamento diário com cálculo de juros compostos.
- Prevenção de crédito duplicado de juros por conta e data de fechamento.
- Persistência dos dados em PostgreSQL com migrations Flyway.
- Interface responsiva e execução integrada por Docker Compose.
- Opcional X1: Fechamento Automático.
- Opcional X2: Saldo ao vivo implementado.

## Tecnologias utilizadas

| Camada | Tecnologias |
| --- | --- |
| Backend | Java 25, Spring Boot 4, Spring Web, Spring Data JPA |
| Segurança | Spring Security, JWT |
| Persistência | PostgreSQL, Hibernate/JPA, Flyway |
| Build do backend | Maven |
| Frontend | React, TypeScript, Vite |
| Interface | Material UI |
| Comunicação HTTP | Axios |
| Navegação | React Router |
| Infraestrutura | Docker, Docker Compose, Nginx |

---

## Arquitetura e organização do código

A aplicação utiliza uma arquitetura em camadas, organizada por funcionalidades. O backend concentra as regras de negócio, enquanto o frontend é responsável pela interação com o usuário e pelo consumo da API REST.

### Visão geral

O sistema é composto por três serviços executados pelo Docker Compose:

- **front:** aplicação React + TypeScript, compilada com Vite e disponibilizada pelo Nginx.
- **app:** API REST em Java 25 e Spring Boot 4, responsável por autenticação, operações financeiras e fechamento diário.
- **db:** PostgreSQL, responsável pela persistência de contas, movimentações, taxas e fechamentos.

O navegador acessa o frontend em `http://localhost:9000` e realiza requisições à API em `http://localhost:8081`.

A comunicação entre o backend e o PostgreSQL ocorre pela rede interna do Docker, utilizando o hostname `db`.

### Organização do backend

O código Java está organizado por funcionalidades no pacote `br.com.contaremunerada`:

```text
backend/
└── src/main/
    ├── java/br/com/contaremunerada/
    │   ├── auth/
    │   ├── config/
    │   ├── conta/
    │   ├── fechamento/
    │   ├── lancamento/
    │   ├── shared/
    │   └── taxa/
    └── resources/
        ├── application.yaml
        └── db/migration/
```

As principais responsabilidades são:

- **Controller:** recebe as requisições HTTP e disponibiliza os endpoints.
- **Service:** implementa os casos de uso, as validações e as regras de negócio.
- **Repository:** realiza o acesso aos dados utilizando Spring Data JPA.
- **Domain:** representa as entidades e os comportamentos do domínio.
- **DTO:** define os dados recebidos e retornados pela API.

Essa organização mantém as responsabilidades separadas e facilita a evolução de cada funcionalidade.

### Modelo de dados

As principais entidades persistidas são:

| Entidade | Responsabilidade |
|---|---|
| `Conta` | Armazena número, titular, hash da senha e saldo |
| `Lancamento` | Registra depósitos, saques e créditos de juros |
| `TaxaDiaria` | Armazena a taxa diária vigente |
| `Fechamento` | Registra a execução e o estado de um fechamento por data |
| `ProcessamentoConta` | Identifica contas já processadas em determinada data de fechamento |

Cada lançamento pertence a uma conta.

O processamento de juros utiliza um registro separado para identificar a combinação de conta e data de fechamento. Isso permite controlar a idempotência mesmo quando nenhum juro precisa ser creditado.

Os dados são persistidos com Spring Data JPA e Hibernate. A estrutura do banco é gerenciada pelo Flyway, por meio de migrations SQL versionadas de V1 a V5, sem depender de `ddl-auto=update`.

### Organização do frontend

O frontend está organizado em componentes e módulos com responsabilidades específicas:

```text
frontend/src/
├── api/
├── auth/
├── components/
├── pages/
├── routes/
├── theme/
├── types/
└── utils/
```

- `api`: centraliza as chamadas HTTP realizadas com Axios.
- `auth`: gerencia o armazenamento local da sessão.
- `components`: contém componentes reutilizáveis, como o diálogo de movimentações.
- `pages`: contém as telas de login, cadastro e painel.
- `routes`: organiza a proteção e navegação das rotas.
- `theme`: centraliza a configuração visual do Material UI.
- `types`: define os contratos TypeScript utilizados pela interface.
- `utils`: contém funções auxiliares, como validação e formatação monetária.

O frontend não calcula saldos, juros ou resultados financeiros. Após cada movimentação confirmada, consulta novamente o saldo e o extrato disponibilizados pelo backend.

### Autenticação e autorização

A autenticação utiliza Spring Security e JWT.

As senhas são armazenadas como hash, utilizando BCrypt. Após o login, o frontend recebe um token JWT e o utiliza nas requisições aos endpoints protegidos.

O backend verifica a autenticação e impede que um cliente consulte ou movimente contas pertencentes a outros usuários.

Quando a API retorna HTTP 401 para uma sessão inválida ou expirada, o frontend descarta a sessão local e redireciona o usuário ao login.

Os endpoints públicos seguem as definições do Anexo do desafio, incluindo autenticação, abertura de conta, configuração da taxa e fechamento diário.

---

## Como executar com Docker Compose

A aplicação pode ser executada integralmente utilizando Docker Compose, sem necessidade de instalar Java, Maven, Node.js ou PostgreSQL diretamente no computador.

### Pré-requisitos

- Git.
- Docker com suporte ao Docker Compose (por exemplo, Docker Desktop).

As portas `8081` e `9000` devem estar disponíveis. A porta `5437` também precisa estar livre caso seja utilizada para acessar o PostgreSQL pelo computador.

### 1. Clonar o repositório

```bash
git clone https://github.com/Weslley-Souza32/desafio-tecnico-ContaRemunerada.git
cd desafio-tecnico-ContaRemunerada
```

### 2. Configurar as variáveis de ambiente

Na raiz do projeto, copie o arquivo `.env.example` para `.env`.

No PowerShell:

```powershell
Copy-Item .env.example .env
```

Em Linux ou macOS:

```bash
cp .env.example .env
```

Edite o arquivo `.env` com os valores desejados.

Exemplo de configuração:

```dotenv
POSTGRES_DB=conta_remunerada
POSTGRES_USER=conta_remunerada
POSTGRES_PASSWORD=substitua_por_uma_senha_local
POSTGRES_PORT=5437
JWT_SECRET_BASE64=substitua_por_uma_chave_base64_valida
```

A variável `JWT_SECRET_BASE64` deve conter uma chave codificada em Base64, gerada a partir de pelo menos 32 bytes aleatórios.

Uma opção para gerar a chave com OpenSSL é:

```bash
openssl rand -base64 32
```

Copie o resultado para `JWT_SECRET_BASE64` no arquivo `.env`.

O `.env` contém configurações locais e não deve ser versionado no Git.

### 3. Iniciar a aplicação

Na raiz do repositório, execute:

```bash
docker compose up
```

O Docker Compose iniciará os três serviços:

| Serviço | Tecnologia | Acesso |
|---|---|---|
| `db` | PostgreSQL 18 | Porta 5437 do computador, por padrão |
| `app` | Java 25 + Spring Boot 4 | http://localhost:8081 |
| `front` | React + Nginx | http://localhost:9000 |

O backend se conecta ao PostgreSQL utilizando o hostname interno `db` e a porta `5432`.

O Flyway aplica automaticamente as migrations necessárias durante a inicialização do backend.

### 4. Acessar a aplicação

Após a inicialização:

**Frontend:** http://localhost:9000

**API:** http://localhost:8081

**Healthcheck:** http://localhost:8081/actuator/health

A consulta ao healthcheck deve retornar HTTP 200, com o status `UP`, quando a aplicação estiver saudável.

O frontend deve ser acessado utilizando `localhost:9000`, conforme a configuração de CORS estabelecida para o desafio.

### 5. Executar em segundo plano

Para iniciar os serviços sem manter o terminal ocupado:

```bash
docker compose up -d
```

Para conferir os contêineres:

```bash
docker compose ps
```

Para consultar os logs:

```bash
docker compose logs --tail=100 app
docker compose logs --tail=100 front
```

### 6. Reconstruir as imagens

Após alterações no código, reconstrua as imagens:

```bash
docker compose up --build -d
```

O frontend utiliza Vite para gerar os arquivos de produção e Nginx para disponibilizá-los. Portanto, alterações no React exigem um novo build da imagem Docker para aparecerem no ambiente conteinerizado.

### 7. Interromper os serviços e preservar os dados

Para interromper e remover os contêineres sem apagar os dados do PostgreSQL:

```bash
docker compose down
```

Os dados permanecem armazenados no volume nomeado `postgres_data`.

Para iniciar novamente:

```bash
docker compose up -d
```

**Atenção:** o comando abaixo remove também os volumes do projeto Compose, incluindo o banco de dados persistido:

```bash
docker compose down -v
```

Utilize `-v` somente quando desejar descartar os dados do ambiente.

### Observações

- O frontend utiliza `http://localhost:8081` como URL da API, configurada durante o build do Vite.
- O navegador acessa a API diretamente; o Nginx serve os arquivos estáticos da interface.
- A comunicação entre Spring Boot e PostgreSQL ocorre pela rede interna do Compose.
- O backend aguarda o healthcheck do PostgreSQL antes de iniciar.
- Os arquivos Docker utilizam builds em múltiplos estágios para separar compilação e execução.

---

## Como executar os testes

O backend possui testes unitários e de integração utilizando JUnit 5, Mockito, Spring Boot Test e Testcontainers.

Os testes cobrem validações do domínio, operações financeiras, autenticação, persistência, concorrência e cálculo de juros.

### Pré-requisitos

Para executar os testes localmente, são necessários:

- JDK 25.
- Docker em execução, utilizado pelo Testcontainers.
- PostgreSQL acessível para o teste de inicialização do contexto completo do Spring Boot.

O projeto possui Maven Wrapper (`mvnw` e `mvnw.cmd`), dispensando a instalação global do Maven.

### Testes unitários

Os testes unitários validam comportamentos específicos utilizando JUnit 5 e Mockito, sem depender diretamente de um banco de dados.

Para executar, por exemplo, os testes da entidade `Conta`, entre na pasta `backend`:

**Windows (PowerShell):**

```powershell
cd backend
.\mvnw.cmd -Dtest=ContaTest test
```

**Linux/macOS:**

```bash
cd backend
./mvnw -Dtest=ContaTest test
```

### Testes de integração

Os testes de integração utilizam o Testcontainers para criar um PostgreSQL temporário.

O Spring Boot se conecta ao banco temporário por meio de `@ServiceConnection`, e o Flyway aplica automaticamente as migrations V1 a V5 antes das verificações.

Não é necessário criar manualmente as tabelas ou preparar dados nesse banco.

Para executar a classe de testes de idempotência do fechamento:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd -Dtest=FechamentoIdempotenciaIntegrationTest test
```

**Linux/macOS:**

```bash
./mvnw -Dtest=FechamentoIdempotenciaIntegrationTest test
```

Esses comandos devem ser executados dentro da pasta `backend`.

### Teste obrigatório do exemplo oficial de juros

O teste `deveCalcularJurosConformeExemploOficialD1aD4`, presente na classe `FechamentoIdempotenciaIntegrationTest`, reproduz o exemplo de cálculo exigido no enunciado.

O cenário utiliza juros compostos e altera a taxa antes do quarto fechamento.

| Fechamento | Operação | Saldo esperado |
|---|---|---|
| D1 | R$ 1.000,00 com taxa `0.0003` | R$ 1.000,30 |
| D2 | Novo fechamento com a mesma taxa | R$ 1.000,60 |
| D3 | Saque de R$ 500,00 antes do fechamento | R$ 500,75 |
| D4 | Alteração da taxa para `0.00035` | R$ 500,93 |

Para executar somente esse teste:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd '-Dtest=FechamentoIdempotenciaIntegrationTest#deveCalcularJurosConformeExemploOficialD1aD4' test
```

**Linux/macOS:**

```bash
./mvnw '-Dtest=FechamentoIdempotenciaIntegrationTest#deveCalcularJurosConformeExemploOficialD1aD4' test
```

### Testes de idempotência e concorrência

A classe `FechamentoIdempotenciaIntegrationTest` também verifica:

- Repetição de fechamento sem duplicação de juros.
- Fechamentos concorrentes para a mesma data.
- Impedimento de uma segunda execução enquanto a primeira está em andamento.
- Reversão de alterações quando ocorre uma falha na gravação dos juros.
- Consistência financeira entre saques e fechamentos concorrentes.
- Casos de saldo zero, taxa ausente e juros arredondados para zero.

Os testes `SacarConcorrenciaIntegrationTest` verificam a consistência de saques e movimentações simultâneas.

### Execução da suíte completa

Para executar todos os testes, o contexto completo do Spring Boot também precisa de um PostgreSQL acessível e das variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET_BASE64`.

É possível iniciar somente o banco pelo Docker Compose, na raiz do repositório:

```bash
docker compose up -d db
```

Depois, configure as variáveis de ambiente no terminal com os mesmos valores definidos no `.env`.

Para execução do Maven no computador, `DB_URL` deve apontar para a porta publicada no host, normalmente:

```text
jdbc:postgresql://localhost:5437/conta_remunerada
```

No PowerShell, por exemplo, com os valores ajustados ao seu ambiente:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5437/conta_remunerada"
$env:DB_USERNAME = "conta_remunerada"
$env:DB_PASSWORD = "senha_configurada_no_env"
$env:JWT_SECRET_BASE64 = "chave_base64_configurada_no_env"

cd backend
.\mvnw.cmd test
```

Em Linux/macOS, defina as variáveis equivalentes no ambiente antes de executar:

```bash
cd backend
./mvnw test
```

A suíte executa testes unitários e de integração. Os testes com Testcontainers utilizam bancos temporários independentes do banco principal do projeto.

### Resultado esperado

O Maven deve finalizar com `BUILD SUCCESS` quando todos os testes passarem.

Os relatórios individuais são gerados na pasta:

```text
backend/target/surefire-reports/
```

As migrations de integração são aplicadas automaticamente pelo Flyway, garantindo que os testes utilizem o esquema versionado do projeto.

---

## Endpoints da API

A API REST é disponibilizada em `http://localhost:8081` e segue os métodos, caminhos, status HTTP e formatos definidos no Anexo do desafio.

### Rotas disponíveis

| Método | Endpoint | HTTP de sucesso | Autenticação |
|---|---|---|---|
| GET | `/actuator/health` | 200 | Pública |
| POST | `/contas` | 201 | Pública |
| POST | `/auth/login` | 200 | Pública |
| GET | `/contas/{id}/saldo` | 200 | JWT |
| POST | `/contas/{id}/depositos` | 201 | JWT |
| POST | `/contas/{id}/saques` | 201 | JWT |
| GET | `/contas/{id}/extrato?page=0&size=20` | 200 | JWT |
| PUT | `/taxa` | 200 | Pública |
| GET | `/taxa` | 200 ou 404 | Pública |
| POST | `/fechamentos?data=AAAA-MM-DD` | 200 | Pública |
| GET | `/fechamentos/{data}` | 200 ou 404 | Pública |

Os endpoints protegidos exigem o cabeçalho:

```http
Authorization: Bearer <token>
```

A API valida o token JWT e verifica se o identificador da conta solicitado pertence ao cliente autenticado.

### Exemplos de requisições

**Abertura de conta**

`POST /contas`

```json
{
  "titular": "Cliente Exemplo",
  "senha": "senha123"
}
```

Resposta HTTP 201:

```json
{
  "id": 1,
  "numero": "NUMERO_GERADO_PELO_SISTEMA"
}
```

A abertura de conta não retorna token. O frontend utiliza o número gerado e a senha informada para realizar o login automaticamente.

**Autenticação**

`POST /auth/login`

```json
{
  "numero": "NUMERO_GERADO_PELO_SISTEMA",
  "senha": "senha123"
}
```

Resposta HTTP 200, com os campos:

```json
{
  "token": "TOKEN_JWT",
  "contaId": 1
}
```

**Consulta de saldo**

`GET /contas/1/saldo`

Resposta HTTP 200:

```json
{
  "contaId": 1,
  "numero": "NUMERO_GERADO_PELO_SISTEMA",
  "titular": "Cliente Exemplo",
  "saldo": "1000.30"
}
```

**Depósito e saque**

`POST /contas/1/depositos`

`POST /contas/1/saques`

Ambos recebem:

```json
{
  "valor": "150.00"
}
```

Operações válidas retornam HTTP 201, sem corpo de resposta.

Os valores monetários devem ser strings decimais, utilizando ponto como separador e no máximo duas casas decimais.

**Extrato**

`GET /contas/1/extrato?page=0&size=20`

A paginação é realizada no servidor, com:

- `page`: índice iniciado em 0.
- `size`: quantidade de lançamentos por página, com padrão 20 e máximo 100.
- Ordenação: lançamentos mais recentes primeiro.

Cada lançamento contém o tipo da movimentação, a data/hora e o valor. Os saques são registrados com valor negativo.

**Configuração da taxa diária**

`PUT /taxa`

```json
{
  "taxaDiaria": "0.0003"
}
```

Retorna HTTP 200 com a taxa configurada.

`GET /taxa` retorna a taxa vigente:

```json
{
  "taxaDiaria": "0.0003"
}
```

Se nenhuma taxa tiver sido configurada, retorna HTTP 404.

**Execução do fechamento**

`POST /fechamentos?data=AAAA-MM-DD`

Executa o fechamento para a data informada e responde após o término do processamento.

Em caso de conclusão bem-sucedida, retorna HTTP 200:

```json
{
  "status": "CONCLUIDO",
  "contasProcessadas": 1
}
```

`GET /fechamentos/{data}` permite consultar o estado do fechamento.

Os status possíveis são `EM_ANDAMENTO`, `CONCLUIDO` e `ERRO`.

O campo `contasProcessadas` representa a quantidade de contas avaliadas, independentemente de terem recebido juros.

Datas futuras não são permitidas e retornam HTTP 422.

### Códigos de erro

Os erros de validação e de acesso seguem o formato:

```json
{
  "codigo": "VALOR_INVALIDO",
  "mensagem": "Descrição do erro."
}
```

| Situação | HTTP | Código |
| --- | --- | --- |
| Valor monetário inválido | 422 | `VALOR_INVALIDO` |
| Saque sem saldo suficiente | 422 | `SALDO_INSUFICIENTE` |
| Token ausente, inválido ou expirado | 401 | `NAO_AUTENTICADO` |
| Acesso a outra conta | 403 | `ACESSO_NEGADO` |

Credenciais incorretas no login retornam HTTP 401.

Outros erros de validação seguem os códigos definidos na implementação, respeitando o formato de erro da API.

---

## Regras financeiras e cálculo dos juros

As regras financeiras são executadas exclusivamente no backend, conforme as regras de negócio do desafio.

### Depósitos, saques e consistência do saldo

Depósitos e saques devem possuir valor maior que zero, com no máximo duas casas decimais.

Cada movimentação concluída produz um lançamento no extrato:

- `DEPOSITO`: lançamento positivo que aumenta o saldo.
- `SAQUE`: lançamento negativo que reduz o saldo.
- `JUROS`: lançamento positivo referente à remuneração diária.

Saques que ultrapassam o saldo disponível são rejeitados.

O saldo é persistido na entidade `Conta` e atualizado juntamente com o lançamento financeiro dentro de uma transação, garantindo a consistência exigida pela RN-03.

### Cálculo dos juros diários

O fechamento calcula os juros de cada conta utilizando a fórmula:

```text
juros = saldoAtual × taxaDiaria
```

O resultado é arredondado para duas casas decimais com `RoundingMode.HALF_EVEN`, também conhecido como arredondamento bancário.

A implementação utiliza `BigDecimal` para representar valores monetários e taxas, preservando a precisão decimal necessária para os cálculos.

O valor creditado é acrescentado ao saldo da conta. Como os fechamentos seguintes utilizam o saldo já atualizado, os juros são compostos.

O fechamento utiliza a taxa vigente no momento da execução, inclusive quando é realizado para uma data de referência anterior.

### Exemplo oficial do desafio

O teste automatizado `deveCalcularJurosConformeExemploOficialD1aD4` reproduz o cenário definido no enunciado.

| Dia | Saldo antes | Taxa | Juros creditados | Saldo final |
|---|---:|---:|---:|---:|
| D1 | R$ 1.000,00 | 0,0300% | R$ 0,30 | R$ 1.000,30 |
| D2 | R$ 1.000,30 | 0,0300% | R$ 0,30 | R$ 1.000,60 |
| D3, após saque de R$ 500,00 | R$ 500,60 | 0,0300% | R$ 0,15 | R$ 500,75 |
| D4 | R$ 500,75 | 0,0350% | R$ 0,18 | R$ 500,93 |

No quarto dia, a taxa é alterada de `0.0003` para `0.00035` antes da execução do fechamento.

### Quando não há crédito de juros

O fechamento não gera lançamento financeiro quando:

- Não existe taxa diária configurada.
- O saldo da conta é zero.
- Os juros calculados são arredondados para R$ 0,00.

Mesmo nesses casos, a conta é considerada processada para aquela data, conforme RN-07.

### Data de referência e data do lançamento

A data informada em `/fechamentos?data=AAAA-MM-DD` identifica o dia de referência do fechamento.

Já o lançamento financeiro de juros recebe a data e a hora reais de sua gravação.

Assim, executar hoje um fechamento referente a um dia anterior não altera artificialmente a data/hora do lançamento para o passado.

O fechamento pode ser executado manualmente pelo endpoint HTTP
ou automaticamente pelo agendador do Spring Framework.

O fechamento automático ocorre diariamente às 00h05, no fuso
`America/Sao_Paulo`, processando a data do dia anterior.

## Como evitamos juros em dobro

A prevenção de juros duplicados é um requisito central da aplicação, conforme RN-06 e RN-10.

A implementação utiliza registros de processamento por conta e data, restrições de integridade no PostgreSQL, bloqueios pessimistas e transações financeiras.

### Registro individual de processamento

A tabela `processamentos_conta`, criada pela migration `V5__create_processamentos_conta.sql`, registra quais contas já foram avaliadas em cada data de fechamento.

Sua chave primária é composta por:

```sql
PRIMARY KEY (conta_id, data_referencia)
```

Essa restrição impede que a mesma conta possua mais de um registro de processamento para uma determinada data.

Antes de calcular os juros, o `ProcessarContaService` verifica se a combinação conta/data já existe. Se existir, a conta não recebe outro crédito.

### Contas que não recebem juros

O registro de processamento é realizado mesmo quando não há juros a creditar, por exemplo:

- Quando não existe uma taxa diária configurada.
- Quando o saldo da conta é zero.
- Quando o cálculo dos juros é arredondado para R$ 0,00.

Isso é necessário porque uma conta já avaliada não deve receber juros retroativamente para a mesma data caso seu saldo ou a taxa sejam alterados posteriormente.

Assim, distinguimos duas informações:

- **Lançamento financeiro:** registra valores efetivamente creditados ou debitados.
- **Registro de processamento:** informa que a conta já foi avaliada naquela data.

### Controle de concorrência

A consulta de contas para movimentações financeiras utiliza `PESSIMISTIC_WRITE`, por meio do método `buscarPorIdComBloqueio` do `ContaRepository`.

Esse bloqueio serializa operações concorrentes sobre a mesma conta, evitando atualizações conflitantes do saldo.

O banco de dados também impede registros duplicados de processamento por meio da chave primária composta.

O controle de estado do fechamento evita que duas execuções da mesma data sejam processadas simultaneamente.

### Atomicidade das operações

O método `ProcessarContaService.processar()` utiliza `@Transactional`.

Dentro da transação são realizados:

1. O bloqueio e a consulta da conta.
2. A verificação de processamento anterior.
3. O cálculo dos juros.
4. O registro da conta como processada.
5. O crédito no saldo e a criação do lançamento de juros, quando aplicáveis.

Se ocorrer uma falha durante essa operação, a transação da conta é revertida, evitando que o saldo seja atualizado sem seu lançamento correspondente.

A mesma estratégia transacional é utilizada nos serviços de depósito e saque, contribuindo para a consistência exigida pela RN-03.

### Processamento em lotes

O `ExecutarFechamentoService` percorre as contas em lotes de até 100 registros.

A busca é realizada por identificadores crescentes, com um limite superior obtido no início do processamento.

Cada conta é processada em sua própria transação, evitando manter uma única transação aberta durante todo o fechamento.

O progresso é registrado em `fechamentos`, cujo campo `contasProcessadas` representa a quantidade de contas avaliadas, tenham recebido juros ou não.

### Repetição de fechamento

Quando o fechamento de uma data é executado novamente, as contas previamente processadas são identificadas pelo registro da combinação conta/data.

Dessa forma, nenhum crédito de juros é repetido.

Fechamentos para datas diferentes continuam permitidos, e cada data possui seu próprio controle de processamento.

### Falhas e recuperação

Os estados possíveis de um fechamento são:

- `EM_ANDAMENTO`: execução iniciada.
- `CONCLUIDO`: processamento finalizado com sucesso.
- `ERRO`: falha identificada durante a execução.

Os estados e o progresso são persistidos em transações independentes, utilizando `Propagation.REQUIRES_NEW`.

Se uma conta apresentar falha, sua transação é revertida, enquanto os processamentos de outras contas já confirmados permanecem persistidos.

Um fechamento em estado `ERRO` pode ser reexecutado. As contas anteriormente processadas são reconhecidas, evitando novos créditos para a mesma data.

**Limitação conhecida:** se a aplicação for interrompida abruptamente durante o fechamento, antes de registrar a conclusão ou o erro, o estado pode permanecer como `EM_ANDAMENTO`. A implementação atual não realiza recuperação automática desse estado após uma interrupção do processo.

A idempotência por conta/data permanece protegida pelos registros de processamento já confirmados, mas a recuperação automática de fechamentos interrompidos é uma melhoria futura.

### Testes automatizados relacionados

A classe `FechamentoIdempotenciaIntegrationTest` contém cenários que verificam:

- Repetição de fechamento sem duplicação de juros.
- Fechamentos concorrentes.
- Tentativa de iniciar uma segunda execução enquanto outra está em andamento.
- Rollback financeiro diante de uma falha simulada no banco.
- Concorrência entre fechamento e saque.
- Processamento de contas sem crédito de juros.

Esses testes utilizam PostgreSQL por meio do Testcontainers, verificando o comportamento da persistência e das transações.

---

## Decisões técnicas

Durante o desenvolvimento, procurei priorizar a correção das regras financeiras, a clareza do código e a facilidade de execução e manutenção.

### Backend — Java 25 e Spring Boot 4

Utilizei Java 25 e Spring Boot 4 conforme os requisitos do desafio.

Escolhi organizar o backend em camadas por funcionalidade, separando Controllers, Services, Repositories, DTOs e entidades de domínio.

Essa organização facilita a identificação das responsabilidades e evita concentrar regras de negócio nos Controllers.

### Frontend — React e TypeScript

Escolhi React com TypeScript por já possuir experiência com essas tecnologias, permitindo dedicar mais tempo às regras financeiras e ao aprendizado do backend em Java.

Utilizei Material UI para construir uma interface consistente e responsiva, Axios para comunicação HTTP e React Router para navegação.

O frontend não realiza cálculos financeiros. Todas as validações críticas e atualizações de saldo permanecem sob responsabilidade da API.

### Banco de dados — PostgreSQL

Escolhi PostgreSQL por sua confiabilidade transacional, suporte a tipos numéricos de precisão decimal, restrições de integridade e mecanismos de controle de concorrência.

O saldo é armazenado na conta e atualizado na mesma transação que registra o lançamento financeiro.

Para proteger operações simultâneas sobre a mesma conta, utilizei bloqueios pessimistas por meio do Spring Data JPA.

### Persistência e migrations

Utilizei Spring Data JPA com Hibernate para persistência e Flyway para versionamento do esquema do banco.

As migrations SQL são aplicadas durante a inicialização da aplicação.

Optei por `ddl-auto: validate`, permitindo que o Hibernate confira a estrutura existente sem criar ou modificar tabelas automaticamente.

### Autenticação e autorização

Utilizei Spring Security com JWT para autenticação stateless.

As senhas são armazenadas como hash BCrypt. O backend valida o token e verifica se a conta acessada pertence ao usuário autenticado.

O frontend mantém a sessão localmente e descarta o token ao sair ou receber uma resposta de sessão inválida.

Os endpoints públicos seguem o contrato do desafio, inclusive os de configuração da taxa e execução do fechamento.

### Precisão monetária

Utilizei `BigDecimal` em vez de `double` ou `float` para representar valores financeiros e taxas.

O cálculo dos juros utiliza `RoundingMode.HALF_EVEN` e duas casas decimais, conforme o enunciado.

Os valores monetários trafegam pela API como strings decimais, evitando inconsistências de representação entre JavaScript e Java.

### Processamento do fechamento

Implementei o fechamento em lotes de até 100 contas, utilizando consultas paginadas por identificador.

Cada conta é processada em uma transação própria, com bloqueio pessimista e registro de processamento por conta/data.

Escolhi manter o registro de processamento separado do lançamento financeiro, permitindo identificar contas já avaliadas mesmo quando não há juros a creditar.

O estado geral do fechamento é persistido separadamente, permitindo acompanhar a execução e registrar falhas.

### Infraestrutura — Docker Compose

Utilizei Docker Compose para integrar PostgreSQL, Spring Boot e React.

Adotei builds em múltiplos estágios para o backend e o frontend. A aplicação React é compilada com Vite e disponibilizada pelo Nginx.

Essa abordagem reduz as dependências exigidas no computador do avaliador e mantém os serviços com os nomes e portas definidos no Anexo.

### Testes automatizados

Utilizei JUnit 5, Mockito, Spring Boot Test e Testcontainers.

Os testes unitários verificam comportamentos isolados, enquanto os testes de integração exercitam operações reais no PostgreSQL, incluindo concorrência, transações, rollback, idempotência e cálculo de juros.

O exemplo oficial D1–D4 foi implementado como teste automatizado, conforme exigência do desafio.

---

## Uso de Inteligência Artificial

Utilizei o ChatGPT como ferramenta de apoio técnico durante o desenvolvimento do desafio.

A IA auxiliou principalmente na interpretação do enunciado, no planejamento das sprints e issues, na discussão de decisões arquiteturais, no aprendizado de Java e Spring Boot, na elaboração de sugestões de implementação e na revisão de erros e resultados dos testes.

Minha experiência anterior é predominantemente com C#/.NET, portanto utilizei comparações entre Spring Boot e ASP.NET Core para compreender conceitos como injeção de dependências, persistência, transações, segurança e organização de serviços.

O código foi implementado e ajustado por mim na IDE. Também executei os comandos, analisei os resultados, realizei os testes e organizei os commits.

As sugestões da IA foram avaliadas antes de serem incorporadas à implementação.

### Sugestões que precisaram de correção

**1. Incompatibilidade de tipagem no Material UI**

Durante a implementação da confirmação de depósitos e saques com a tecla Enter, foi sugerido utilizar `FormEvent<HTMLFormElement>` no manipulador de envio.

O TypeScript apontou incompatibilidade com a tipagem esperada pelo slot do Material UI.

Após analisar o erro, ajustei a assinatura do manipulador para utilizar `SyntheticEvent`, mantendo o envio pelo formulário e o comportamento esperado.

**2. Propriedade incompatível com a versão do Material UI**

Foi sugerida a utilização de `disableEscapeKeyDown` no diálogo de movimentações, mas essa propriedade não estava disponível na versão utilizada.

A incompatibilidade foi identificada durante a implementação.

A solução foi utilizar o callback `onClose` e verificar o motivo do fechamento, preservando o controle necessário enquanto uma operação financeira está em andamento.

**3. Simulação de falha de rede no navegador**

Durante os testes de movimentações financeiras, uma orientação inicial para bloquear requisições por padrões genéricos no Chrome DevTools não produziu o bloqueio esperado.

O problema foi identificado ao observar que requisições continuavam sendo concluídas na aba Network.

A correção foi utilizar o bloqueio da URL efetiva da requisição e verificar o comportamento de erro sem repetir automaticamente uma operação cujo resultado era desconhecido.

### Aprendizados

O uso da IA contribuiu para acelerar o entendimento de ferramentas e conceitos, mas também demonstrou a importância de validar sugestões na versão real das bibliotecas e no comportamento observado da aplicação.

Procurei utilizar a IA como apoio ao raciocínio e à revisão, mantendo a responsabilidade pela implementação, pelos testes e pelas decisões técnicas.

---

## Testes realizados e resultados

Durante o desenvolvimento, foram realizados testes automatizados e validações manuais para verificar as regras de negócio, a integração entre os serviços e o comportamento da interface.

### Testes automatizados implementados

O backend possui testes unitários com JUnit 5 e Mockito e testes de integração com Spring Boot Test e Testcontainers.

A cobertura implementada inclui:

- Validação de valores monetários, depósitos e saques.
- Autenticação JWT e autorização por conta.
- Persistência de saldo e lançamentos.
- Consistência financeira em operações concorrentes.
- Rollback de operações financeiras diante de falhas.
- Aplicação das migrations Flyway em PostgreSQL temporário.
- Processamento do fechamento em lotes.
- Cálculo dos juros conforme o exemplo oficial D1–D4.
- Idempotência de fechamentos repetidos.
- Concorrência entre fechamentos e movimentações.
- Processamento de contas que não recebem juros.
- Verificação da data de referência utilizada pelo fechamento automático.
- Validação da expressão cron e do fuso horário do agendamento.

Os comandos para execução estão descritos na seção **Como executar os testes**.

### Validações manuais realizadas

| Cenário | Resultado observado |
| --- | --- |
| Cadastro e login | Funcionamento confirmado |
| Login automático após cadastro | Funcionamento confirmado |
| Consulta de saldo e extrato | Funcionamento confirmado |
| Depósitos e saques válidos | HTTP 201 |
| Saldo insuficiente | HTTP 422 |
| Valores monetários inválidos | Rejeição confirmada nos cenários executados |
| Token inválido | HTTP 401 e tratamento da sessão |
| Acesso a outra conta | HTTP 403 nos cenários executados |
| Atualização de saldo e extrato | Funcionamento confirmado |
| Prevenção de clique duplo | Um único POST confirmado |
| Interface responsiva | Verificada em diferentes tamanhos de tela |
| Confirmação de movimentações com Enter | Funcionamento confirmado em desenvolvimento e Docker |
| Integração frontend e backend | Funcionamento confirmado |
| Docker Compose | Inicialização dos três serviços confirmada |
| Healthcheck da API | HTTP 200 |
| Flyway em banco vazio | Migrations V1 a V5 aplicadas |
| Reinicialização dos contêineres | Persistência de dados confirmada |
| Scheduler X1 com backend no Docker | Inicialização confirmada |
| Atualização automática do saldo a cada 30 segundos | Funcionamento confirmado |
| Atualização do saldo após fechamento | Funcionamento confirmado |
| Cancelamento do polling após logout | Funcionamento confirmado |

### Ambiente de integração

A execução completa com Docker Compose foi validada com PostgreSQL, Spring Boot e React.

Também foi utilizado um projeto Compose isolado para verificar a inicialização do banco sem dados anteriores e a aplicação das migrations.

Após interromper e reiniciar os serviços sem remover os volumes, foi possível acessar os dados previamente cadastrados.

Os testes automatizados de integração utilizam PostgreSQL temporário, permitindo verificar o comportamento real das transações e restrições do banco.

As validações descritas correspondem aos cenários realizados durante o desenvolvimento, sem representar uma certificação de ausência de defeitos.

---

## Funcionalidades opcionais

Foram implementadas as duas funcionalidades opcionais propostas no desafio.

| Extra | Funcionalidade | Situação |
|---|---|---|
| X1 | Fechamento automático diário às 00h05, referente ao dia anterior | Implementado |
| X2 | Atualização automática do saldo em até um minuto após o fechamento | Implementado e validado |

### X1 — Fechamento automático

O agendamento utiliza `@Scheduled` do Spring Framework, com execução diária às 00h05 no fuso `America/Sao_Paulo`.

A data de referência corresponde ao dia anterior, calculada por meio de um `Clock` injetável para facilitar os testes automatizados.

O scheduler reutiliza o `ExecutarFechamentoService`, preservando as regras financeiras e os controles de idempotência existentes.

Foram aprovados dois testes automatizados que verificam a data utilizada e a configuração cron. O backend também iniciou corretamente no Docker com o agendamento habilitado.

O disparo efetivo às 00h05 ainda não foi observado. Caso a aplicação esteja desligada naquele horário, o agendamento não executa automaticamente a tarefa perdida.

### X2 — Atualização automática do saldo

O painel React realiza consultas periódicas ao endpoint de saldo a cada 30 segundos, sem exigir interação do usuário.

A atualização é silenciosa e não interfere no indicador de carregamento das operações manuais.

O polling é cancelado quando o usuário sai do painel.

O comportamento foi validado após movimentações externas e após um fechamento financeiro, confirmando a atualização automática do saldo sem recarregar a página.

---

## Melhorias futuras e limitações

O desenvolvimento priorizou os requisitos obrigatórios e a consistência das operações financeiras.

Algumas melhorias que poderiam ser realizadas com mais tempo são:

### Recuperação automática de fechamentos interrompidos

Atualmente, uma interrupção abrupta da aplicação durante um fechamento pode deixar o registro com status `EM_ANDAMENTO`.

Uma melhoria seria implementar um mecanismo de identificação e recuperação de fechamentos interrompidos, preservando os registros de processamento por conta/data para evitar juros duplicados.

### Observabilidade

Adicionar logs estruturados e métricas específicas para operações financeiras, tempo de processamento dos fechamentos, falhas e tentativas concorrentes.

Isso facilitaria o diagnóstico e o acompanhamento da aplicação em ambientes com maior volume de contas.

### Evolução dos testes

Ampliar a cobertura automatizada do contrato HTTP e incluir mais cenários de integração ponta a ponta.

Também seria possível adicionar uma pipeline de integração contínua para executar os testes automaticamente a cada alteração enviada ao repositório.

### Evolução da operação

Em um ambiente de produção, os endpoints de configuração da taxa e execução do fechamento precisariam de controles administrativos apropriados.

No desafio, esses endpoints permanecem públicos para atender ao contrato exigido pela equipe avaliadora.

Também seria importante evoluir o gerenciamento de credenciais e segredos para mecanismos adequados a um ambiente produtivo.