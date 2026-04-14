# 📦 Envio Rápido API

API RESTful desenvolvida para **cálculo de cotações de frete**, **gerenciamento de usuários** e **autenticação JWT**.  
Construída com **Spring Boot**, com padrão REST e incluindo documentação **OpenAPI 2.8.14**.

---

## 🧭 Índice

- [Sobre](#-sobre)
- [Funcionalidades](#-funcionalidades)
- [Tecnologias](#-tecnologias)
- [Execução](#-execução)
- [Autenticação](#-autenticação)
- [Endpoints](#-endpoints)
    - [Autenticação](#-autenticação)
    - [Usuários](#-usuários)
    - [Cotações de Frete](#-cotações-de-frete)
- [DTOs e Schemas](#-dtos-e-schemas)
- [Erros e Respostas](#-erros-e-respostas)
---

## 🧩 Sobre

O **Envio Rápido API** é uma aplicação que oferece integração com serviços externos para validação de CEP e cálculo de frete, a partir das dimensões da caixa e CEPs de origem e destino informados. A API permite também a gestão e atualização das solicitações de envio.

A aplicação também gerencia **usuários com diferentes permissões (USER e ADMIN)**, incluindo:
- Criação e autenticação de usuários.
- Promoção de usuários a administradores.
- Controle de acesso por meio de tokens **JWT**.

---

## 🚀 Funcionalidades

- Autenticação e autorização via JWT.
- CRUD completo de usuários.
- Validação de CEP de origem e destino via integração com API externa
- Cálculo de cotação de fretes via integração com API externa.
- Armazenamento, gestão e consulta de cotações por usuário.
- Endpoints seguros e segregados por roles (`USER`, `ADMIN`).
- Padrão consistente de respostas e tratamento de exceções.

---

## 🛠️ Tecnologias

| Tecnologia                    | Descrição                         |
|-------------------------------|-----------------------------------|
| **Java 21**                   | Linguagem base da aplicação       |
| **Spring Boot**               | Framework principal               |
| **Spring Security + OAuth2T** | Autenticação e autorização        |
| **Spring Data JPA**           | Persistência de dados             |
| **Hibernate Validator**       | Validação de requisições          |
| **OpenAPI 2.8.14 / Swagger**  | Documentação dos endpoints        |
| **Maven**                     | Gerenciador de dependências       |
| **RabbitMQ 4.2.0-management** | Broker de mensagens assíncronas   |
| **JaCoCo**                    | Ferramenta de cobertura de testes |

---
## ⚙️ Execução
### **1. Clonar o repositório**
```bash
git clone https://git.gft.com/rnzr/envio-rapido-api.git
```
### **2. Configurar o ambiente**
Você encontra as configurações gerais da aplicação em `application.properties`, apenas garanta que tenha o mysql na sua máquina 
e ajuste o username e password conforme necessidade. Antes de iniciar a aplicação é necessário iniciar o container do RabbitMQ, para tal realize o seguinte comando:

```bash
docker-compose up -d
```
- Você pode checar a interface gráfica pelo link a seguir, utilizando como username e password `guest`, conforme configurado no `application.properties`:
```
http://localhost:15672 
```
- O envio e consumo das mensagens é demonstrado pelo terminal da aplicação
### **3. Executar a aplicação**
```bash
mvn spring-boot:run
```

### **4. Acessar documentação Swagger**
```
http://localhost:8080/swagger-ui/index.html
```

### **5. Cobertura dos Testes Unitários**
Você pode checar a cobertura dos testes unitários utilizando o JaCoCo pelo comando a seguir:
```bash
mvn clean test jacoco:report
```
É possível abrir o relatório gerado pelo navegador que será criado em:  target/site/jacoco/index.html

---

## 🔑 Autenticação

A API utiliza **JWT Bearer Tokens**.  
Para acessar os endpoints protegidos, é necessário autenticar-se e enviar o token retornado no header:

```
Authorization: Bearer {token}
```

### Usuário padrão gerado na inicialização:
Na inicialização da aplicação é gerado um usuário com permissóes de administrador para fins de teste.  
Para acessar esse usuário utilize as credenciais abaixo no login.   
Se desejar interromper essa ação, exclua o arquivo intitulado **AdminUserConfig** e exclua o usuário do banco de dados.
```
"email": "admin@admin.com"
"password": "admin123"
```

---

## 🌐 Endpoints

### 🔹 Autenticação

| Método | Endpoint | Descrição |
|---------|-----------|-----------|
| **POST** | `/api/login` | Autentica usuário e retorna token JWT. |

---

### 🔹 Usuários

| Método      | Endpoint | Descrição                                                      | Permissão    |
|-------------|-----------|----------------------------------------------------------------|--------------|
| **POST**    | `/api/users` | Cria novo usuário                                              | PÚBLICO      |
| **PUT**     | `/api/users` | Atualiza dados do usuário pelo Id (próprio, ou outro se ADMIN) | USER / ADMIN |
| **GET**     | `/api/users/{id}` | Busca usuário pelo Id                                          | USER / ADMIN |
| **DELETE**  | `/api/users/{id}` | Deleta usuário pelo Id (próprio, ou outro se ADMIN)            | USER / ADMIN |
| **GET**     | `/api/users/all` | Lista todos os usuários                                        | ADMIN        |
| **PATCH**   | `/api/users/promote/{id}` | Promove usuário a ADMIN                                        | ADMIN        |
| **HEAD**    | `/api/users/{id}` | Checa pelo ID se usuário existe                                | USER / ADMIN |
| **OPTIONS** | `/api/users` | Mostra nos headers todos os métodos existentes na rota         | USER / ADMIN |

---

### 🔹 Cotações de Frete

| Método | Endpoint       | Descrição                             | Permissão    |
|---------|----------------|---------------------------------------|--------------|
| **POST** | `/api/envios`  | Calcula e salva cotação de frete      | USER / ADMIN |
| **GET** | `/api/envios/{id}` | Busca cotação de frete pelo Id        | USER / ADMIN |
| **PUT** | `/api/envios/{id}` | Atualiza cotação existente pelo Id    | USER / ADMIN |
| **DELETE** | `/api/envios/{id}` | Deleta cotação                        | USER / ADMIN |
| **GET** | `/api/envios/user` | Lista cotações do usuário autenticado | USER / ADMIN |
| **GET** | `/api/envios/all` | Lista todas as cotações cadastradas   | ADMIN        |
| **OPTIONS** | `/api/envios` | Mostra nos headers todos os métodos existentes na rota | USER / ADMIN |

---

## 🧱 DTOs e Schemas
### **LoginRequestDto**
```json
{
  "email": "user@exemplo.com",
  "password": "senha123"
}
```

### **UserRequestDto**
```json
{
  "name": "João da Silva",
  "email": "user@example.com",
  "password": "senha123",
  "phone": "(15) 98765-4321"
}
```

### **UserResponseDto**
```json
{
  "id": "uuid",
  "name": "João da Silva",
  "email": "user@example.com",
  "phone": "(15) 98765-4321",
  "role": "USER"
}
```

### **ShippingRequestDto**
```json
{
  "nomeRemetente": "João Antônio",
  "endereco": "Rua exemplo, 123",
  "cepOrigem": "12345678",
  "cepDestino": "87654321",
  "alturaCaixa": 20,
  "larguraCaixa": 30,
  "comprimentoCaixa": 40,
  "pesoCaixa": 2.5
}
```

### **ShippingResponseDto**
```json
{
  "nomeRemetente": "João da Silva",
  "cepOrigem": "12345678",
  "cepDestino": "87654321",
  "frete": {
    "valorPAC": "25.90",
    "prazoPAC": "5 dias",
    "valorSEDEX": "39.90",
    "prazoSEDEX": "2 dias"
  },
  "mensagem": "Cotação realizada com sucesso."
}
```

### **FindQuoteResponseDto**
```json
{
  "id": "uuid",
  "nomeRemetente": "João da Silva",
  "cepOrigem": "12345678",
  "cepDestino": "87654321",
  "frete": {
    "valorPAC": "25.90",
    "prazoPAC": "5 dias",
    "valorSEDEX": "39.90",
    "prazoSEDEX": "2 dias"
  },
  "mensagem": "Cotação realizada com sucesso."
}
```

---

## ⚠️ Erros e Respostas

### **ValidationErrorDto**
```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Erro de validação nos campos obrigatórios",
  "errors": {
    "email": "Formato inválido"
  },
  "path": "/api/users",
  "timestamp": "2025-11-09T21:00:00Z"
}
```

### **ErrorResponseDto**
```json
{
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Usuário não encontrado",
  "path": "/api/users/{id}",
  "timestamp": "2025-11-09T21:00:00Z"
}
```

---
