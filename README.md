# Loja de Câmeras 2026

API didática do tema **loja de câmeras**, desenvolvida a partir da estrutura do curso de Spring Boot 2026.

O projeto de referência do professor é o [suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026). Este repositório é o projeto temático do estudante e não aponta para o remoto do professor.

## Domínio

- Categoria de câmera: classificação do estoque (DSLR, Mirrorless, Action Cam, Compacta, Cinema).
- Câmera: item identificado por SKU, com saldo e valor unitário.
- Fornecedor: distribuidor opcional identificado por CNPJ.
- Pessoa, Cliente e Colaborador: identidade civil e papéis comerciais (aula 10).
- Venda e ItemVenda: pedido aberto, itens com `cameraId` e baixa transacional de estoque (aula 10).
- ContaAcesso, JWT, refresh token, auditoria e proteção de login (aulas 11-17).

Ficha completa: [docs/tema-do-projeto.md](docs/tema-do-projeto.md)

## Requisitos

- Java 21
- Git
- IntelliJ IDEA (ou Maven Wrapper)
- Docker Desktop / PostgreSQL local, como nas aulas do curso

## Executando o projeto

Na primeira execução, copie `.env.example` para `.env`, preencha as senhas dos bancos, gere `JWT_SECRET` (Base64 com no mínimo 32 bytes) e mantenha esse arquivo fora do Git. Para um banco vazio, configure o administrador inicial, execute uma vez com `INITIAL_ADMIN_ENABLED=true` e depois volte a variável para `false`.

No Windows:

```powershell
Copy-Item .env.example .env
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

No macOS ou Linux:

```bash
cp .env.example .env
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Com a aplicação iniciada, acesse <http://localhost:8080/api/health>. A resposta esperada é `OK`.

A documentação interativa fica em <http://localhost:8080/swagger-ui.html>. O contrato OpenAPI está em `/v3/api-docs`. No Swagger, autorize com o Bearer JWT obtido em `/api/autenticacao/login`.

Crie no PostgreSQL os bancos `lojacameras2026_dev` e `lojacameras2026_test`, com o usuário informado no `.env`.

## Modelo de domínio

```text
CategoriaCamera 1 ─────── N Camera
Fornecedor      1 ─────── N Camera
Pessoa          1 ───── 0..1 Cliente
Pessoa          1 ───── 0..1 Colaborador
Pessoa          1 ───── 0..1 ContaAcesso 1 ───── N PerfilAcesso
ContaAcesso     1 ─────── N SessaoRefreshToken
Cliente         1 ─────── N Venda
Colaborador     1 ─────── N Venda
Venda           1 ─────── N ItemVenda  N ─────── 1 Camera
```

O fornecedor de uma câmera é opcional. As classes estão no pacote `com.curso.lojacameras.domain`. O Liquibase cria e versiona o esquema; o Hibernate apenas o valida. Os profiles `dev`, `test` e `prod` usam PostgreSQL.

## API

As aulas 08-17 acrescentam CRUD, paginação, vendas, lock de estoque, JWT, autorização e auditoria.

- Categorias: `/api/categorias-cameras`
- Fornecedores: `/api/fornecedores`
- Câmeras: `/api/cameras` (estoque com `PESSIMISTIC_WRITE`)
- Pessoas: `/api/pessoas`
- Clientes: `/api/clientes`
- Colaboradores: `/api/colaboradores`
- Vendas: `/api/vendas` (itens com `cameraId`; finalização bloqueia câmeras por id)
- Autenticação: `/api/autenticacao/login`, `/refresh`, `/logout`, `/logout-todos`
- Contas: `/api/contas-acesso` (criação, perfis e status exigem `ADMINISTRADOR`)
- Auditoria: `/api/auditoria-seguranca` (somente administrador)
- Saúde: `GET http://localhost:8080/api/health` (público)
- Swagger UI: <http://localhost:8080/swagger-ui.html> (público)

Rotas de `/api/**` exigem `Authorization: Bearer <accessToken>` com perfil `OPERADOR` ou `ADMINISTRADOR`. Exclusões e gestão de contas exigem `ADMINISTRADOR`. Login inválido, senha errada ou bloqueio temporário respondem o mesmo **401**. Cadastro duplicado responde **409**.

No IntelliJ, abra [http/lojacameras.http](http/lojacameras.http): faça o login, copie o `accessToken` e use o header Bearer nos demais pedidos.

Coleção Postman, no mesmo formato executável da aula 17 do professor. Importe e substitua a coleção antiga:

- [postman/Loja-de-Cameras-2026.postman_collection.json](postman/Loja-de-Cameras-2026.postman_collection.json)

Antes do Collection Runner, deixe a aplicação no ar com o profile `dev`. A variável `adminPassword` da coleção já usa o mesmo valor de exemplo de `INITIAL_ADMIN_PASSWORD` em `.env.example`. O administrador inicial é criado só na primeira subida com `INITIAL_ADMIN_ENABLED=true`; depois a variável volta para `false`.

A ordem das pastas segue o laboratório do curso: infraestrutura → login do administrador, conta OPERADOR, 403, renovação e revogação → categoria, fornecedor e câmera → consultas, alterações, estoque, filtros e erros → pessoas, clientes, colaboradores e vendas → proteção da exclusão histórica → login genérico e auditoria. Identificadores, CPF, CNPJ e tokens são gravados automaticamente. Health e login não enviam Bearer.

## Conferência no PostgreSQL

Banco: `lojacameras2026_dev`. Script: [docs/sql/verificar-cadastros.sql](docs/sql/verificar-cadastros.sql)

```sql
SELECT id, nome, status FROM categoria_camera ORDER BY id;
SELECT id, razao_social, cnpj, status FROM fornecedor ORDER BY id;
SELECT id, sku, descricao, saldo_estoque, valor_unitario, categoria_camera_id, fornecedor_id
FROM camera
ORDER BY id;
```

Exemplo de cadastro de câmera (use os `id` devolvidos pelos POSTs anteriores):

```json
{
  "sku": "CAM-NIKON-Z8",
  "descricao": "Nikon Z8",
  "saldoEstoque": 3.000,
  "valorUnitario": 21990.00,
  "estoqueMinimo": 1.000,
  "categoriaId": 1,
  "fornecedorId": 1
}
```

## Testes

No Windows:

```powershell
.\mvnw.cmd test
```

No macOS ou Linux:

```bash
./mvnw test
```

Os testes de persistência usam `lojacameras2026_test` e leem `DB_TEST_PASSWORD` do `.env`. Para cobertura JaCoCo (mínimo 70% de linhas e 40% de branches):

```powershell
.\mvnw.cmd clean verify
```

O relatório HTML fica em `target/site/jacoco/index.html`.
