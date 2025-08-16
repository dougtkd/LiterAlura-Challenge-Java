# Literalura — Catálogo de Livros (Spring Boot + PostgreSQL + Gutendex)

[![Java](https://img.shields.io/badge/Java-21-007396?logo=java)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.x-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql)](https://www.postgresql.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](#licença)

Aplicação **CLI** que consome a API pública **[Gutendex](https://gutendex.com/)** para buscar livros/autores e persiste os dados em **PostgreSQL** usando **Spring Boot 3 + Spring Data JPA**.  
Você pode importar por título, listar livros e autores, contar livros por idioma e verificar autores vivos em um determinado ano.

---

## Sumário
- [Tecnologias](#tecnologias)
- [Como funciona](#como-funciona)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Pré-requisitos](#pré-requisitos)
- [Configuração do banco](#configuração-do-banco)
- [Configuração da aplicação](#configuração-da-aplicação)
- [Executando o projeto](#executando-o-projeto)
- [Menu e funcionalidades](#menu-e-funcionalidades)
- [Consultas derivadas & estatísticas](#consultas-derivadas--estatísticas)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)
- [Licença](#licença)
- [Créditos](#créditos)

---

## Tecnologias
- Java **21**
- Spring Boot **3.5.x**
- Spring Data JPA (Hibernate **6.x**)
- PostgreSQL **17**
- Jackson **2.19.x** (parse JSON)
- Java **HttpClient** (JDK) para chamadas HTTP

---

## Como funciona
1. O usuário interage com um **menu no terminal**.
2. Ao buscar um livro por título, a app consulta a **Gutendex** (`/books/?search=`), normaliza o resultado (mantendo **apenas 1 idioma** e **1 autor**, conforme desafio) e **salva** no Postgres.
3. As outras opções leem diretamente do banco via **Spring Data JPA**.

> **Observação do desafio**  
> Para simplificar as consultas: mantém-se **somente o primeiro idioma** e **somente o primeiro autor** retornados pela API.

---

## Estrutura do projeto
```
src/main/java/br/com/literalura/literalura
├── cli/
│   └── MenuRunner.java              # Interface de linha de comando (CommandLineRunner)
├── http/
│   ├── GutendexClient.java          # Cliente HTTP + utilidades de parsing
│   └── dto/
│       ├── GutendexPageDto.java     # Página de resultados da Gutendex
│       ├── GutendexBookDto.java     # Estrutura de livro (JSON Gutendex)
│       └── GutendexAuthorDto.java   # Estrutura de autor (JSON Gutendex)
├── domain/
│   ├── Autor.java                   # Entidade JPA Autor
│   └── Livro.java                   # Entidade JPA Livro (muitos-para-um Autor)
├── repo/
│   ├── AutorRepository.java         # Spring Data JPA
│   └── LivroRepository.java         # Spring Data JPA
└── service/
    └── CatalogoService.java         # Orquestra importação e consultas
```

---

## Pré-requisitos
- JDK 21
- Maven 3.9+ (ou `./mvnw`)
- PostgreSQL 15+ (recomendado 17)

---

## Configuração do banco
Crie usuário e banco (ajuste se necessário):

```sql
-- cria usuário com login
CREATE ROLE literalura LOGIN PASSWORD 'literalura';

-- cria banco com owner 'literalura'
CREATE DATABASE literalura OWNER literalura ENCODING 'UTF8';
```

> No **pgAdmin**: crie o servidor local, depois `Databases > Create > Database...` e selecione `Owner = literalura`.

---

## Configuração da aplicação
Arquivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=literalura
spring.datasource.password=literalura

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Opcional – logs de SQL com parâmetros:
# logging.level.org.hibernate.SQL=debug
# logging.level.org.hibernate.orm.jdbc.bind=trace
```

---

## Executando o projeto

```bash
# na raiz do projeto
./mvnw spring-boot:run
# ou
mvn spring-boot:run
```

> Alternativa (jar): `mvn -DskipTests package` e depois `java -jar target/literalura-*.jar`

---

## Menu e funcionalidades

Exemplo de opções (podem variar conforme sua implementação):

1. **Buscar livro por título** (consulta a Gutendex e salva Livro + Autor)
2. **Listar todos os livros**
3. **Listar autores**
4. **Listar autores vivos em um ano**
5. **Estatísticas por idioma** (contagem de livros por idioma, ex.: `pt` e `en`)
0. **Sair**

Exemplo de saída ao listar livros:

```
Total encontrado: 12
1) Dom Casmurro | downloads=1615
2) Memorias Posthumas de Braz Cubas | downloads=739
3) Poesias Completas | downloads=398
...
```

---

## Consultas derivadas & estatísticas

**Repos:**

```java
// LivroRepository.java
long countByIdiomaIgnoreCase(String idioma);
List<Livro> findAllByIdiomaIgnoreCaseOrderByTituloAsc(String idioma);

// AutorRepository.java
// Autores "vivos" no ano X (ano >= birthYear e ano <= deathYear)
List<Autor> findByBirthYearLessThanEqualAndDeathYearGreaterThanEqual(Integer birthMax, Integer deathMin);

// Alternativa para "vivos em X" (menos verbosa):
List<Autor> findByBirthYearLessThanEqualAndDeathYearGreaterThanEqual(Integer ano, Integer ano2);
```

**Exemplo de estatística:**

```
Livros em PT-BR (pt): 12
Livros em EN (en): 8
```

---

## Troubleshooting

**1) `password authentication failed for user "postgres"` / `28P01`**  
Confira `spring.datasource.username/password` e se o usuário existe com a senha correta.

**2) `CREATE DATABASE não pode ser executado dentro de um bloco de transação`**  
Crie o DB fora de uma transação (no Query Tool do pgAdmin, desabilite transação automática ou rode direto).

**3) Erro 500 ao consultar Gutendex**  
A API pode oscilar. Tente novamente. O `GutendexClient` trata e exibe mensagem amigável.

**4) Acentos/UTF-8**  
Garanta `ENCODING 'UTF8'` no banco e que o projeto está em UTF-8.

---

## Roadmap
- [ ] Paginação e filtros adicionais (autor/idioma direto na API)
- [ ] Exportar relatórios (CSV/JSON)
- [ ] Testes Unitários/Integração
- [ ] Expor REST API (substituir CLI por endpoints)
- [ ] Docker (Postgres + app)

---

## Créditos
Projeto desenvolvido no programa **ONE/Alura**.  
API pública: **Gutendex** — catálogo de ebooks do *Project Gutenberg*.
