# Loja de Câmeras 2026

API didática do tema **loja de câmeras**, desenvolvida a partir da estrutura do curso de Spring Boot 2026.

O projeto de referência do professor é o [suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026). Este repositório é o projeto temático do estudante e não aponta para o remoto do professor.

## Domínio

- Categoria de câmera: classificação do estoque (DSLR, Mirrorless, Action Cam, Compacta, Cinema).
- Câmera: item identificado por SKU, com saldo e valor unitário.
- Fornecedor: distribuidor opcional identificado por CNPJ.

Ficha completa: [docs/tema-do-projeto.md](docs/tema-do-projeto.md)

## Requisitos

- Java 21
- Git
- IntelliJ IDEA (ou Maven Wrapper)
- Docker Desktop / PostgreSQL local, como nas aulas do curso

## Executando o projeto

Na primeira execução, copie `.env.example` para `.env`, preencha `DB_DEV_PASSWORD` e `DB_TEST_PASSWORD` e mantenha esse arquivo fora do Git.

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

Crie no PostgreSQL os bancos `lojacameras2026_dev` e `lojacameras2026_test`, com o usuário informado no `.env`.

## Modelo de domínio

```text
CategoriaCamera 1 ─────── N Camera
Fornecedor      1 ─────── N Camera
```

O fornecedor de uma câmera é opcional. As classes estão no pacote `com.curso.lojacameras.domain`. O Liquibase cria e versiona o esquema; o Hibernate apenas o valida. Os profiles `dev`, `test` e `prod` usam PostgreSQL.

## API

- `http://localhost:8080/api/health`
- `http://localhost:8080/api/categorias-cameras`
- `http://localhost:8080/api/fornecedores`
- `http://localhost:8080/api/cameras`

Os contratos usam DTOs, validação de entrada e respostas de erro padronizadas.

Coleção Postman da Aula 07: [docs/postman/lojacameras2026.postman_collection.json](docs/postman/lojacameras2026.postman_collection.json)

Exemplo de cadastro de câmera:

```json
{
  "sku": "CAM-SONY-A7IV",
  "descricao": "Sony Alpha A7 IV",
  "saldoEstoque": 4.000,
  "valorUnitario": 12990.00,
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

Os testes de persistência usam `lojacameras2026_test` e leem `DB_TEST_PASSWORD` do `.env`.
