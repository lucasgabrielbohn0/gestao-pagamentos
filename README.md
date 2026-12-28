# Gestão de Pagamentos e Dias Trabalhados

Desenvolvi este sistema para acompanhar quanto já recebi e quanto ainda tenho a receber pelos dias que trabalhei. Comecei com um menu no terminal e adicionei uma API REST com Spring Boot. Os dois usam o mesmo banco PostgreSQL e compartilham o cálculo do saldo.

Um dia inteiro vale **R$ 100** e meio dia vale **R$ 50**. O sistema subtrai os pagamentos recebidos do valor total dos dias trabalhados. Se eu receber mais do que o total registrado, o saldo fica negativo.

## Funcionalidades

No **terminal**, é possível registrar, listar e excluir dias trabalhados e pagamentos, além de consultar o saldo. A **API REST** oferece os quatro endpoints abaixo.

| Método | Caminho | Operação | Sucesso |
| --- | --- | --- | --- |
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

O exemplo acompanha um dia de trabalho de **R$ 100** e um pagamento de **R$ 40**. Com um banco de teste inicialmente vazio, o saldo final será de **R$ 60**.

### 1. Registre um dia de trabalho pelo terminal

Execute `Main` e escolha a opção **1**. Informe a data `15 12 26`, a descrição `Instalação de prateleiras` e a opção **1** para dia inteiro.

### 2. Consulte os dias trabalhados

Execute `GestaoPagamentoApplication` e mantenha a API em execução durante os próximos passos. No Postman, selecione **GET**, cole a URL e clique em **Send**. Deixe o corpo vazio em todas as consultas GET.

```text
http://localhost:8080/registros-de-trabalho
```

A resposta esperada é `200 OK` com o dia cadastrado pelo terminal.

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

A resposta esperada é **`201 Created` com o corpo vazio**. Cada envio cria um novo pagamento. Para conferir o cadastro, faça a consulta do próximo passo.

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

O campo de data se chama `data` nos pagamentos e `date` nos registros de trabalho.

### 5. Consulte o saldo

Faça uma requisição **GET** para a URL abaixo.

```text
http://localhost:8080/saldo
```

A resposta esperada é `200 OK` com o valor que falta receber.

```json
{
  "saldo": 60.00
}
```

O dia trabalhado continua valendo R$ 100. O pagamento de R$ 40 reduz o saldo para R$ 60. A opção **4** do terminal mostra o mesmo resultado.

## Organização do código

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Recebe as requisições HTTP e monta as respostas da API. |
| `dto` | Define os campos que a API recebe e devolve em JSON. |
| `ui` | Exibe os menus e lê as entradas no terminal. |
| `domain` | Representa os pagamentos e dias trabalhados e valida seus dados. |
| `Financeiro` | O serviço `ControleFinanceiro` consulta os totais nos dois repositórios e calcula o saldo. |
| `repository` | Executa as consultas e alterações no PostgreSQL com JDBC. |
| `database` | Abre a conexão com o banco de dados. |
