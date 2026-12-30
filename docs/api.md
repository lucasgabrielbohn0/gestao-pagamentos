# Como testar a API no Postman

Siga as [instruções de execução](../README.md#como-executar-localmente) e inicie `GestaoPagamentoApplication`. Use a URL base `http://localhost:8080` antes de cada caminho.

Use um banco de teste vazio para reproduzir os saldos. Os passos finais excluem os dados que você cadastrar. No Postman, escolha **Body → raw → JSON** para os pedidos `POST` e **Body → none** para `GET` e `DELETE`.

## 1. Registre um dia trabalhado

**`POST /registros-de-trabalho`**

```json
{
  "data": "2026-12-15",
  "descricao": "Instalação de prateleiras",
  "periodo": "DIA_INTEIRO"
}
```

Informe a data no formato `AAAA-MM-DD`. A descrição é opcional. A aplicação calcula o valor pelo período. `DIA_INTEIRO` vale R$ 100 e `MEIO_DIA` vale R$ 50.

## 2. Registre um pagamento

**`POST /pagamentos`**

```json
{
  "valor": 40.00,
  "data": "2026-12-15"
}
```

Informe um valor positivo e a data do pagamento. Os dois cadastros retornam **`201 Created` sem corpo**. Envie cada pedido apenas uma vez, pois cada envio bem-sucedido cria uma nova linha.

## 3. Encontre os IDs

As duas listagens retornam `200 OK`. O PostgreSQL gera os IDs de cada tabela separadamente. Os exemplos usam `7` para o trabalho e `23` para o pagamento. Substitua esses números pelos IDs que aparecerem nas suas respostas.

**`GET /registros-de-trabalho`**

```json
[
  {
    "id": 7,
    "data": "2026-12-15",
    "valor": 100,
    "descricao": "Instalação de prateleiras"
  }
]
```

A resposta dos registros de trabalho agora inclui `id` e usa `data` no lugar de `date`. Se você já consumia a versão anterior da API, atualize a leitura desse campo.

**`GET /pagamentos`**

```json
[
  {
    "id": 23,
    "valor": 40.00,
    "data": "2026-12-15"
  }
]
```

## 4. Consulte cada item pelo ID

Cada consulta retorna `200 OK` com um único objeto JSON. Confira se os campos são iguais aos do item correspondente na lista.

| Método | URL de exemplo | Resultado esperado |
| --- | --- | --- |
| `GET` | `http://localhost:8080/registros-de-trabalho/7` | Dia trabalhado de R$ 100 |
| `GET` | `http://localhost:8080/pagamentos/23` | Pagamento de R$ 40 |

Se o ID não existir na tabela consultada, a resposta será `404 Not Found` sem corpo.

## 5. Confira o saldo

**`GET /saldo`** retorna `200 OK`. Dos R$ 100 pelo dia trabalhado, R$ 40 já foram pagos.

```json
{
  "saldo": 60.00
}
```

Se você escolheu `MEIO_DIA` no primeiro passo, o saldo será de R$ 10.

## 6. Exclua os dados de teste

Confira os IDs antes de excluir. Execute os pedidos na ordem abaixo. Os valores da tabela consideram um dia inteiro de trabalho.

| Pedido | Resposta esperada | O que conferir |
| --- | --- | --- |
| `DELETE /pagamentos/23` | `204 No Content` | O pagamento foi excluído. |
| `GET /saldo` | `200 OK` | O valor a receber voltou a R$ 100. |
| `GET /pagamentos/23` | `404 Not Found` | O pagamento já não existe. |
| `DELETE /pagamentos/23` | `404 Not Found` | A segunda tentativa mantém o saldo em R$ 100. |
| `DELETE /registros-de-trabalho/7` | `204 No Content` | O dia trabalhado foi excluído. |
| `GET /registros-de-trabalho/7` | `404 Not Found` | O registro já não existe. |
| `DELETE /registros-de-trabalho/7` | `404 Not Found` | A segunda tentativa não altera os dados. |
| `GET /saldo` | `200 OK` | Com as duas tabelas vazias, o saldo é zero. |

As respostas de exclusão têm corpo vazio. Repetir o mesmo `DELETE` mantém o recurso ausente, mesmo que o código HTTP mude de `204` para `404`. Esse comportamento é um exemplo de idempotência.
