# Desafio Técnico - API de Pagamentos (Fadesp)

Esta é uma API RESTful desenvolvida em Spring Boot para o recebimento e processamento de pagamentos de débitos (pessoas físicas e jurídicas), contemplando uma rigorosa máquina de estados para transição de status.

## Tecnologias Utilizadas

* **Java 17**
* **Spring Boot 3.2.x** (Web, Data JPA, Validation)
* **H2 Database** (Banco de dados em memória)
* **Maven** (Gerenciador de dependências)
* **JUnit 5 & Mockito** (Testes Unitários e de Integração Web)
* **Docker & Docker Compose** (Containerização e orquestração)

## Arquitetura e Estrutura do Projeto

O projeto foi construído utilizando a **Arquitetura em Camadas (Layered Architecture)**, o que facilita a separação de responsabilidades (SOLID), a manutenção e a testabilidade do código.

A estrutura de pacotes (`com.fadesp.teste_tecnico`) está organizada da seguinte forma:

* **`controller`**: Camada de apresentação REST. Mapeia os endpoints, recebe as requisições, aciona os serviços e devolve os DTOs.
* **`domain`**: Contém as entidades de banco de dados (`Pagamento`) e os Enums de regras de negócio (`MetodoPagamento`, `StatusPagamento`).
* **`dto`**: Objetos de Transferência de Dados. Usados para blindar as entidades internas e aplicar validações estruturais (`@Valid`, `@NotNull`, etc) nas requisições e respostas.
* **`exception`**: Tratamento global de exceções (`GlobalExceptionHandler`) para garantir que a API sempre retorne respostas padronizadas em JSON (ex: HTTP 400 para erros estruturais e HTTP 422 para quebra de regra de negócio).
* **`repository`**: Interfaces do Spring Data JPA para comunicação com o banco de dados H2.
* **`service`**: Coração da aplicação. Contém todas as regras de negócio, validações condicionais e o controle da máquina de estados de pagamentos.

## Decisões Arquiteturais e de Performance

* **Java Puro (Sem Lombok):** Optou-se por não utilizar o Lombok para garantir maior compatibilidade, evitar dependências ocultas no processo de compilação e manter o tempo de *build* otimizado.
* **Paginação:** Todos os endpoints de listagem utilizam `Pageable` nativo do Spring, garantindo que a API não sofra problemas de sobrecarga de memória (OutOfMemory) ao lidar com grandes volumes de pagamentos.
* **Filtros Dinâmicos (ExampleMatcher vs. Criteria API):** Para atender ao requisito de filtros dinâmicos mantendo a premissa de "não criar complexidade desnecessária", utilizou-se o `ExampleMatcher` do Spring Data. 
  * *Observação de Performance:* O uso do `StringMatcher.CONTAINING` gera uma query com `LIKE '%valor%'`. Em bancos de dados relacionais de produção, o uso do curinga `%` no início da string impede a utilização de índices (B-Tree), resultando em *Full Table Scans*. Para uma evolução futura visando alta escalabilidade, o ideal seria refatorar essa busca utilizando **JPA Specifications (Criteria API)** ou tecnologias de busca especializadas (como Elasticsearch).

## Como Executar o Projeto

Você pode executar o projeto de duas formas: nativamente usando o Maven ou através de containers via Docker.

### Opção 1: Via Docker (Recomendado)

A aplicação foi empacotada utilizando *Multi-stage Build*, garantindo uma imagem final extremamente leve contendo apenas a JRE.

1. Certifique-se de ter o Docker e o Docker Compose instalados.
2. Na raiz do projeto, execute o comando:
   ```bash
   docker compose up --build -d
   ```
3. A API estará disponível em `http://localhost:8080`.

### Opção 2: Localmente (Maven)

1. Certifique-se de ter o Java 17 e o Maven instalados.
2. Na raiz do projeto, execute:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## Como Testar

### 1. Postman
Na raiz do projeto, há uma pasta chamada `/postman` contendo o arquivo `desafio-pagamentos-collection.json`.
Basta importar este arquivo no seu Postman ou Insomnia para ter acesso a todos os testes de rotas pré-configurados (caminhos felizes e tristes).

### 2. Acesso ao Banco de Dados (H2 Console)
Com a aplicação rodando, acesse o painel do banco de dados pelo navegador:
* **URL:** `http://localhost:8080/h2-console`
* **JDBC URL:** `jdbc:h2:mem:pagamentosdb`
* **User Name:** `sa`
* **Password:** *(deixe em branco)*

## Testes Automatizados

O projeto possui uma cobertura de testes rigorosa para garantir a integridade da máquina de estados e das regras de negócio.
* **Testes Unitários:** Focados na camada `Service`, simulando o repositório com Mockito para validar todas as transições de status possíveis.
* **Testes de Integração Web (`@WebMvcTest`):** Focados na camada `Controller` para garantir que as validações de DTOs e as exceções de negócio retornem os status HTTP corretos (200, 201, 204, 400 e 422).

Para rodar os testes manualmente, execute:
```bash
mvn test
```