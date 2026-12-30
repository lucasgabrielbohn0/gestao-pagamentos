# Gestão de Pagamentos e Dias Trabalhados

Desenvolvi este sistema para acompanhar quanto já recebi e quanto ainda tenho a receber pelos dias que trabalhei. Comecei com um menu no terminal e adicionei uma API REST com Spring Boot. Os dois usam o mesmo banco PostgreSQL e compartilham o cálculo do saldo.

Um dia inteiro vale **R$ 100** e meio dia vale **R$ 50**. O sistema subtrai os pagamentos recebidos do valor total dos dias trabalhados. Se eu receber mais do que o total registrado, o saldo fica negativo.

## API REST

A API permite cadastrar, listar, consultar por ID e excluir pagamentos e dias trabalhados. Para saber quanto ainda falta receber, consulte o saldo.

| Método | Caminho | Operação | Resposta |
| --- | --- | --- | --- |
| `POST` | `/registros-de-trabalho` | Registra um dia inteiro ou meio dia. | `201` |
| `GET` | `/registros-de-trabalho` | Lista os dias trabalhados. | `200` |
| `GET` | `/registros-de-trabalho/{id}` | Consulta um dia trabalhado. | `200` ou `404` |
| `DELETE` | `/registros-de-trabalho/{id}` | Exclui um dia trabalhado. | `204` ou `404` |
| `POST` | `/pagamentos` | Registra um pagamento recebido. | `201` |
| `GET` | `/pagamentos` | Lista os pagamentos. | `200` |
| `GET` | `/pagamentos/{id}` | Consulta um pagamento. | `200` ou `404` |
| `DELETE` | `/pagamentos/{id}` | Exclui um pagamento. | `204` ou `404` |
| `GET` | `/saldo` | Consulta o saldo a receber. | `200` |

As listas vêm em ordem crescente de data e retornam `[]` quando estão vazias. Use o `id` da lista correspondente no lugar de `{id}`. Se o registro não existir, a consulta e a exclusão por ID retornam `404 Not Found`.

O [guia da API no Postman](docs/api.md) mostra como registrar um dia de R$ 100, lançar um pagamento de R$ 40, conferir o saldo de R$ 60 e testar as exclusões.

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
