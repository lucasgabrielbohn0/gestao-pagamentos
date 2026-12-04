# Gestão de Pagamentos e Dias Trabalhados

Aplicação de terminal que desenvolvi para acompanhar os pagamentos dos trabalhos que faço com meu padrinho. Uso o sistema no dia a dia para registrar os dias trabalhados, anotar os pagamentos recebidos e saber quanto ainda tenho a receber.

## Funcionalidades

- Registrar, listar e excluir dias trabalhados.
- Registrar, listar e excluir pagamentos.
- Consultar o saldo a receber pelo menu. O saldo é a diferença entre o valor total dos dias trabalhados e o total dos pagamentos registrados.

## Tecnologias

Java 21, JDBC, PostgreSQL e Maven.

## Como executar

### 1. Baixe o projeto

```bash
git clone https://github.com/lucasgabrielbohn0/gestao-pagamentos.git
```

Abra a pasta `gestao-pagamentos` no IntelliJ IDEA, importe o projeto pelo `pom.xml` e selecione um JDK 21.

### 2. Prepare o PostgreSQL

No pgAdmin, use a ferramenta **Query Tool** para executar os scripts nesta ordem:

1. Abra o banco `postgres` e execute [`sql/01_criar_banco.sql`](sql/01_criar_banco.sql) com o **Auto-commit** ligado. Se o banco `gestao_pagamento_dia` já existir, siga para o próximo passo.
2. Abra o banco `gestao_pagamento_dia` e execute [`sql/02_criar_tabelas.sql`](sql/02_criar_tabelas.sql). Esse script cria as tabelas `pagamentos` e `registros_trabalho`.

### 3. Configure a senha e abra o menu

A aplicação se conecta ao PostgreSQL em `localhost:5432`, com o usuário `postgres` e o banco `gestao_pagamento_dia`. A senha é lida da variável de ambiente `DB_PASSWORD`.

1. No IntelliJ, abra **Run → Edit Configurations** e selecione a configuração de execução da classe `com.gestao.pagamento.Main`. Se ela ainda não existir, crie uma configuração do tipo **Application** para essa classe.
2. Em **Environment variables**, adicione `DB_PASSWORD` e informe a senha do seu PostgreSQL. Salve a configuração localmente, com **Store as project file** desmarcado.
3. Execute a classe [`Main`](src/main/java/com/gestao/pagamento/Main.java) pela configuração que você acabou de editar.

## Teste rápido

Em um banco recém-criado, registre um dia trabalhado de R$ 100 e um pagamento de R$ 40. Consulte o saldo pelo menu. O valor esperado é R$ 60. Feche e abra o programa para conferir se os registros continuam na listagem.

## Organização do código

| Pacote ou arquivo | Responsabilidade |
| --- | --- |
| `Main.java` | Inicializa os repositórios e os menus e inicia a aplicação. |
| `ui` | Exibe os menus e recebe as entradas do usuário no terminal. |
| `domain` | Representa os pagamentos e os registros de trabalho. |
| `Financeiro` | Reúne a lógica de consulta do saldo. |
| `repository` | Grava e consulta os registros no PostgreSQL com JDBC. |
| `database` | Configura e abre a conexão com o banco. |
