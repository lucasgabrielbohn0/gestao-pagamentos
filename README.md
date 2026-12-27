# Gestão de Pagamentos e Dias Trabalhados

Desenvolvi este projeto para acompanhar quanto ainda tenho a receber pelos dias que trabalhei. Comecei com um menu no terminal e adicionei uma API REST com Spring Boot para consultar os dias trabalhados. As duas formas de acesso usam o mesmo banco PostgreSQL.

| Onde usar | O que é possível fazer |
| --- | --- |
| Terminal | Registrar, listar e excluir dias trabalhados e pagamentos, além de consultar o saldo. |
| API REST | Listar os dias trabalhados em JSON, do mais antigo ao mais recente, com `GET /registros-de-trabalho`. |

Um dia inteiro vale **R$ 100** e meio dia vale **R$ 50**. O saldo é a soma dos valores dos dias trabalhados menos o total dos pagamentos recebidos. Se os pagamentos superarem o valor dos dias registrados, o saldo fica negativo.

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

Com a classe `GestaoPagamentoApplication` em execução, crie uma requisição no Postman, selecione **GET** e cole a URL abaixo. Deixe o corpo da requisição vazio e clique em **Send**.

```text
http://localhost:8080/registros-de-trabalho
```

Se ainda não houver dias cadastrados, a resposta esperada é **`200 OK`** com uma lista vazia (`[]`).

### Teste com um dia trabalhado

Para conferir se a API lê os dados cadastrados pelo terminal, comece com um banco de teste vazio.

1. Execute `Main` e escolha **1** para registrar um dia de trabalho.
2. Digite `15 12 26` para 15 de dezembro de 2026. Use dois dígitos para dia, mês e ano, separados por espaços.
3. Informe `Instalação de prateleiras` como descrição e escolha **1** para dia inteiro.
4. Com a API em execução, repita a requisição no Postman. O resultado esperado é **`200 OK`** com o seguinte JSON.

```json
[
  {
    "date": "2026-12-15",
    "valor": 100,
    "descricao": "Instalação de prateleiras"
  }
]
```

Para testar o saldo, escolha **5** no menu e informe a data `15 12 26` e o valor `40` para registrar um pagamento de R$ 40. Consulte o saldo pela opção **4**. O valor esperado é **R$ 60**. A API continua mostrando R$ 100 porque o campo `valor` representa o dia trabalhado.

## Organização do código

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Recebe a requisição HTTP e monta a resposta com os registros de trabalho. |
| `dto` | Define os campos que a API devolve em JSON. |
| `ui` | Exibe os menus e lê as entradas no terminal. |
| `domain` | Representa os pagamentos e os dias trabalhados. |
| `Financeiro` | Calcula o saldo a receber. |
| `repository` | Executa as consultas e alterações no PostgreSQL com JDBC. |
| `database` | Abre a conexão com o banco de dados. |
