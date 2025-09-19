# 🔗 URL Shortener API

Um serviço de encurtamento de URLs robusto construído com **Spring Boot**, oferecendo gerenciamento de URLs para usuários registrados, autenticação JWT e rastreamento de cliques.

---

## ✨ Funcionalidades

- **Encurtamento de URLs:** Converta URLs longas em links curtos e fáceis de compartilhar.  
- **Gerenciamento de Usuários:**
  - Registro de novos usuários.
  - Login com JWT (JSON Web Token).  
- **Autenticação JWT:** Proteção de rotas para usuários autenticados.  
- **Contador de Cliques:** Rastreie acessos de cada link encurtado.  
- **Edição de URLs:** Usuários podem atualizar links encurtados.  
- **Exclusão de URLs:** Remova URLs encurtadas de forma segura.  
- **Proteção de Rotas:** Apenas o dono do link pode manipulá-lo.  
- **Documentação Interativa (Swagger/OpenAPI):**
  - Interface web para explorar e testar endpoints.
  - Suporte a autenticação JWT no Swagger UI.

---

## 🚀 Tecnologias Utilizadas

- **Java 21**  
- **Spring Boot 3.3.x**  
- **Spring Web** (APIs REST)  
- **Spring Data JPA** (persistência de dados)  
- **PostgreSQL** (banco de dados relacional)  
- **Spring Security** (autenticação/autorização)  
- **JJWT** (JSON Web Tokens)  
- **Lombok** (redução de boilerplate)  
- **Springdoc OpenAPI** (Swagger UI)  
- **Maven** (build e dependências)

---

## 📁 Estrutura do Projeto
```
.
├── src/
│   ├── main/
│   │   ├── java/com/pizzy/url_shorter/
│   │   │   ├── auth/        # Login e registro (controllers e DTOs)
│   │   │   ├── config/      # Configurações (Security, JWT, Swagger)
│   │   │   ├── controller/  # Controllers REST (UrlController)
│   │   │   ├── model/       # Entidades (User, Url, Role)
│   │   │   ├── repository/  # Repositórios Spring Data JPA
│   │   │   ├── service/     # Regras de negócio (JWT, UrlService)
│   │   │   └── UrlShorterApplication.java
│   │   └── resources/
│   │       └── application.properties
├── pom.xml
└── README.md
```

## ⚙️ Configuração e Instalação

### Pré-requisitos

- **Java 21** ou superior  
- **Maven 3.x**  
- **PostgreSQL** (ou Docker para rodar o banco)  

### 1. Clonar o Repositório

git clone https://github.com/Pizzy-23/url-shorter.git
cd url-shorter

### 2. Configurar Banco de Dados PostgreSQL

Com Docker:

docker run --name some-postgres   -e POSTGRES_DB=shortener_db   -e POSTGRES_USER=postgres   -e POSTGRES_PASSWORD=123456   -p 5432:5432 -d postgres

### 3. Configurar application.properties

spring.datasource.url=jdbc:postgresql://localhost:5432/shortener_db
spring.datasource.username=postgres
spring.datasource.password=123456
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret=CHAVE_SUPER_SECRETA_BASE64

### 4. Executar a Aplicação

./mvnw clean install
./mvnw spring-boot:run

Aplicação disponível em:  
👉 http://localhost:8080

---

## 🗺️ Endpoints Principais

### 🔑 Autenticação (Públicos)

- POST /auth/register → Registra novo usuário  
- POST /auth/login → Login e retorno do JWT  

### 🔗 Gerenciamento de URLs (Protegidos - JWT)

- POST /url-shorter/shorten → Encurtar URL  
- GET /url-shorter/my-urls → Listar URLs do usuário  
- PUT /url-shorter/{shortUrlToken} → Atualizar URL original  
- DELETE /url-shorter/{shortUrlToken} → Excluir URL  

### 🌍 Redirecionamento (Público)

- GET /url-shorter/{shortUrlToken} → Redireciona para URL original e incrementa contador  

### 🧪 Teste de Serviço (Público)

- GET /url-shorter/test → Verifica se API está online  

---

## 📖 Documentação Swagger

Após iniciar a aplicação, acesse:  

👉 http://localhost:8080/swagger-ui.html  

Lá é possível:  
1. Registrar/Login e obter o JWT.  
2. Autorizar no Swagger clicando em **Authorize** e fornecendo Bearer <TOKEN>.  
3. Testar todos os endpoints protegidos diretamente.  

---

## ✅ Status do Projeto

✔️ Funcional  
🚀 Preparado para desenvolvimento e deploy  

---

## 📜 Licença

Este projeto é de código aberto, sob a licença **MIT**.
