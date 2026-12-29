# Gestão de Pagamentos e Dias Trabalhados

Desenvolvi este sistema para acompanhar quanto já recebi e quanto ainda tenho a receber pelos dias que trabalhei. Comecei com um menu no terminal e adicionei uma API REST com Spring Boot. Os dois usam o mesmo banco PostgreSQL e compartilham o cálculo do saldo.

Um dia inteiro vale **R$ 100** e meio dia vale **R$ 50**. O sistema subtrai os pagamentos recebidos do valor total dos dias trabalhados. Se eu receber mais do que o total registrado, o saldo fica negativo.

## Funcionalidades

Pela **API REST**, é possível registrar e listar dias trabalhados e pagamentos, além de consultar o saldo. Por enquanto, a exclusão de registros e pagamentos está disponível apenas no **menu do terminal**.

| Método | Caminho | Operação | Sucesso |
| --- | --- | --- | --- |
| `POST` | `/registros-de-trabalho` | Registra um dia inteiro ou meio dia de trabalho. | `201 Created` sem corpo |
| `GET` | `/registros-de-trabalho` | Lista os dias trabalhados em ordem crescente de data. | `200 OK` |
| `POST` | `/pagamentos` | Registra um pagamento recebido. | `201 Created` sem corpo |
| `GET` | `/pagamentos` | Lista os pagamentos em ordem crescente de data. | `200 OK` |
| `GET` | `/saldo` | Consulta o saldo a receber. | `200 OK` |

As listagens retornam `[]` quando não há registros. Se as duas tabelas estiverem vazias, o saldo é zero.

## Como executar localmente

O projeto usa Java 21, Spring Boot, Spring Web MVC, JDBC, PostgreSQL e Maven. As instruções abaixo usam IntelliJ IDEA, pgAdmin e Postman.

### 1. Abra o projeto

```bash
git clone https://github.com/lucasgabrielbohn0/gestao-pagamentos.git
```

Abra a pasta `gestao-pagamentos` no IntelliJ IDEA, selecione o JDK 21 e carregue as dependências do Maven pelo [`pom.xml`](pom.xml).

### 2. Prepare o PostgreSQL

No **Query Tool** do pgAdmin, execute os scripts na ordem abaixo.

1. No banco `postgres`, execute [`01_criar_banco.sql`](sql/01_criar_banco.sql) com o **Auto-commit** ligado. Pule esta etapa se o banco `gestao_pagamento_dia` já existir.
2. Abra o **Query Tool** no banco `gestao_pagamento_dia` e execute [`02_criar_tabelas.sql`](sql/02_criar_tabelas.sql) para criar as tabelas `registros_trabalho` e `pagamentos`.

### 3. Escolha como iniciar a aplicação

| Para abrir | Execute a classe |
| --- | --- |
| API REST | [`GestaoPagamentoApplication`](src/main/java/com/gestao/pagamento/GestaoPagamentoApplication.java) |
| Menu do terminal | [`Main`](src/main/java/com/gestao/pagamento/Main.java) |

As duas classes estão no pacote `com.gestao.pagamento`. A conexão JDBC usa `localhost:5432`, o banco `gestao_pagamento_dia` e o usuário `postgres`.

1. No IntelliJ, abra **Run → Edit Configurations**. Selecione ou crie uma configuração do tipo **Application** para a classe escolhida.
2. Em **Environment variables**, defina `DB_PASSWORD` com a senha local do usuário `postgres`. Deixe **Store as project file** desmarcado.
3. Salve e execute a configuração. Se for usar o terminal e a API, configure a variável nas duas execuções.

## Como testar a API no Postman

Execute `GestaoPagamentoApplication` e mantenha a API em execução durante os cinco passos. Use um banco de teste vazio para reproduzir os resultados. Cada **POST** bem-sucedido cria um novo registro.

Neste exemplo, um dia inteiro de trabalho vale **R$ 100**. Depois de registrar um pagamento de **R$ 40**, o saldo a receber deve ser **R$ 60**.

### 1. Registre um dia de trabalho

No Postman, selecione **POST** e use a URL abaixo.

```text
http://localhost:8080/registros-de-trabalho
```

Em **Body → raw → JSON**, cole o exemplo e clique em **Send**.

```json
{
  "data": "2026-12-15",
  "descricao": "Instalação de prateleiras",
  "periodo": "DIA_INTEIRO"
}
```

Informe a `data` no formato `AAAA-MM-DD` e escolha um `periodo`. A `descricao` é opcional. A API define o valor do trabalho com base no período.

| `periodo` | Valor registrado |
| --- | ---: |
| `DIA_INTEIRO` | R$ 100 |
| `MEIO_DIA` | R$ 50 |

A resposta esperada é **`201 Created` com o corpo vazio**.

### 2. Consulte os dias trabalhados

Na mesma URL, troque o método para **GET**, selecione **Body → none** e clique em **Send**.

```text
http://localhost:8080/registros-de-trabalho
```

A resposta esperada é `200 OK`. O campo de data se chama `data` no cadastro e `date` na listagem. Confira se `valor` corresponde ao período escolhido.

```json
[
  {
    "date": "2026-12-15",
    "valor": 100,
    "descricao": "Instalação de prateleiras"
  }
]
```

### 3. Cadastre um pagamento

Selecione **POST** e use a URL abaixo.

```text
http://localhost:8080/pagamentos
```

Em **Body → raw → JSON**, envie um valor positivo e a data no formato `AAAA-MM-DD`. O PostgreSQL gera o ID automaticamente.

```json
{
  "valor": 40.00,
  "data": "2026-12-15"
}
```

A resposta esperada é **`201 Created` com o corpo vazio**. Para conferir o cadastro, faça a consulta do próximo passo.

### 4. Confira o pagamento cadastrado

Na mesma URL, troque o método para **GET** e selecione **Body → none**.

```text
http://localhost:8080/pagamentos
```

A resposta esperada é `200 OK`. O ID pode variar.

```json
[
  {
    "id": 1,
    "valor": 40.00,
    "data": "2026-12-15"
  }
]
```

### 5. Consulte o saldo

Faça uma requisição **GET** sem corpo para a URL abaixo.

```text
http://localhost:8080/saldo
```

A resposta esperada é `200 OK` com o valor que falta receber.

```json
{
  "saldo": 60.00
}
```

Para testar `MEIO_DIA`, repita o exemplo em um banco de teste vazio, alterando apenas o `periodo` do primeiro passo. O saldo esperado será de **R$ 10** após o pagamento de R$ 40.

## Organização do código

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Recebe as requisições HTTP e monta as respostas da API. |
| `dto` | Define os campos que a API recebe e devolve em JSON. |
| `ui` | Exibe os menus e lê as entradas no terminal. |
| `domain` | Valida os dados de pagamentos e dias trabalhados. [`RegistroTrabalho.criar()`](src/main/java/com/gestao/pagamento/domain/RegistroTrabalho.java) define o valor do trabalho de acordo com o período. |
| `Financeiro` | O serviço `ControleFinanceiro` consulta os totais nos dois repositórios e calcula o saldo. |
| `repository` | Executa as consultas e alterações no PostgreSQL com JDBC. |
| `database` | Abre a conexão com o banco de dados. |
