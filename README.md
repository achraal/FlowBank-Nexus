# 🏦 FlowBank-Nexus

[![Java](https://img.shields.io/badge/Java-21-orange.svg?logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4%20%2F%204.x-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.3-blue.svg?logo=spring)](https://spring.io/projects/spring-cloud)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0.1%20%2F%201.1.2-green.svg?logo=spring)](https://spring.io/projects/spring-ai)
[![Model Context Protocol](https://img.shields.io/badge/Protocol-MCP%20Streamable%20HTTP-purple.svg)](https://modelcontextprotocol.io/)
[![Angular](https://img.shields.io/badge/Angular-22-DD0031.svg?logo=angular)](https://angular.dev/)
[![Keycloak](https://img.shields.io/badge/IAM-Keycloak%2026-4D4D4D.svg?logo=keycloak)](https://www.keycloak.org/)
[![Apache Kafka](https://img.shields.io/badge/Event%20Streaming-Apache%20Kafka%203.9-231F20.svg?logo=apachekafka)](https://kafka.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL%2016-336791.svg?logo=postgresql)](https://www.postgresql.org/)
[![Zipkin](https://img.shields.io/badge/Tracing-Zipkin-FF6600.svg)](https://zipkin.io/)
[![Ollama](https://img.shields.io/badge/LLM-Ollama%20(Qwen%203.5)-black.svg?logo=ollama)](https://ollama.com/)
[![Telegram Bot](https://img.shields.io/badge/Telegram-Bot%20API-blue.svg?logo=telegram)](https://core.telegram.org/bots)
[![Discord Bot](https://img.shields.io/badge/Discord-Bot%20API-5865F2.svg?logo=discord)](https://discord.com/developers/docs)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**FlowBank-Nexus** is a next-generation distributed e-banking platform powered by **Spring Cloud**, **Spring AI**, **Angular 22**, **Keycloak**, **Apache Kafka**, **PostgreSQL**, **Zipkin**, and Anthropic's **Model Context Protocol (MCP)**. It integrates an intelligent multi-agent banking assistant that autonomously queries and interacts with distributed microservices over MCP Streamable HTTP, accessible across a modern **Angular Web Portal**, **Telegram**, **Discord**, and **Reactive Streaming REST APIs**.

---

## 📑 Table of Contents

- [Architectural Overview](#-architectural-overview)
- [System Architecture Diagram](#-system-architecture-diagram)
- [Ecosystem & Services Catalog](#-ecosystem--services-catalog)
- [Angular Web Application](#-angular-web-application)
- [Model Context Protocol (MCP) & AI Integration](#-model-context-protocol-mcp--ai-integration)
- [Event-Driven Architecture, Notifications & Observability](#-event-driven-architecture-notifications--observability)
- [Multi-Channel Bot Interfaces](#-multi-channel-bot-interfaces)
- [Technology Stack](#-technology-stack)
- [Prerequisites & Environment Setup](#-prerequisites--environment-setup)
- [Getting Started](#-getting-started)
- [Endpoints & Dashboards](#-endpoints--dashboards)
- [Application Screenshots & Verification (V2)](#-application-screenshots--verification-v2)
- [Previous Screenshots (V1)](#-previous-screenshots-v1)
- [License](#-license)

---

## 🏛 Architectural Overview

FlowBank-Nexus decouples core banking domains into resilient microservices with centralized configuration, OAuth2/OIDC security, event-driven messaging, distributed tracing, and AI tool orchestration via **MCP**:

- **Centralized Configuration & Discovery**: `config-service` serves unified configuration to all microservices, while `discovery-service` (Netflix Eureka) manages dynamic service registration and discovery.
- **API Gateway & Security (Keycloak)**: `gateway-service` (Spring Cloud Gateway) handles dynamic routing and CORS, secured by **Keycloak 26** (OAuth2/OIDC, JWT, OTP 2FA, role-based access for Clients and Advisors/Conseillers, and a custom `flowbank-nexus` theme).
- **Database-per-Service (PostgreSQL 16 + Flyway)**: Dedicated PostgreSQL databases (`customer_db`, `ebank_db`, `credit_db`, `keycloak_db`) initialized automatically via Docker, with **Flyway** managing schema migrations for `customer-service`, `ebank-service`, and `credit-service`.
- **Core Banking, Batch & Resilience**:
  - `customer-service`: Customer management & MCP Server.
  - `ebank-service`: Current & Savings accounts, transfers, operation history, **Spring Batch** bank statements (*batch relevés*), **Resilience4j** circuit breaker on OpenFeign calls, and MCP Server.
  - `credit-service`: Credit request submission, approval workflow, and MCP Server.
  - `analytics-service`: Real-time analytics and Kafka event consumption.
- **Event-Driven Messaging (Apache Kafka KRaft)**: Publishes bank operation events (`bank-operations-events`) and credit decision events (`credit-decisions-events`) to drive real-time Angular notifications, Email alerts (Mailpit / SMTP), and Telegram notifications.
- **MCP Client/Server Topology & AI Assistant**: Domain services act as **MCP Servers** (`/mcp`). `ebank-bot` acts as an **MCP Client** orchestrating Spring AI tool calls with `ChatMemory`, reactive streaming (`Flux<String>`), Telegram, and Discord integration.
- **Distributed Observability (Zipkin)**: End-to-end trace propagation across Gateway, Microservices, Kafka, and `ebank-bot` for latency and error diagnostics.

---

## 📐 System Architecture Diagram

![FlowBank-Nexus System Architecture](screens/architecture/flowbank_nexus_architecture.png)

<details>
<summary>View interactive Mermaid diagram</summary>

```mermaid
flowchart TB
    subgraph Users & Channels [" Client & Messaging Channels "]
        U1[" Angular 22 Portal (:4200 / Nginx :80)\n• Keycloak Auth + OTP\n• Advisor & Client Dashboards\n• Transfers, Statements & Credit\n• Streaming AI Chat "]
        TG[" Telegram Bot (Multimodal & Alerts) "]
        DC[" Discord Bot "]
    end

    subgraph Security [" Identity & Access Management "]
        KC[" Keycloak 26 (:8180)\n(flowbank-realm + Custom Theme + OTP) "]
    end

    subgraph Edge [" Edge, Config & Discovery "]
        GW[" API Gateway (:5555)\n(Spring Cloud Gateway + JWT + CORS) "]
        EUK[" Discovery Service (:8761)\n(Eureka Server) "]
        CFG[" Config Service (:9999)\n(Spring Cloud Config) "]
    end

    subgraph EventObs [" Event Streaming, Mail & Observability "]
        KF[" Apache Kafka KRaft (:9092)\n• bank-operations-events\n• credit-decisions-events "]
        ZP[" Zipkin (:9411)\n(Distributed Tracing) "]
        MAIL[" SMTP / Mailpit\n(Email Notifications) "]
    end

    subgraph AIAgentLayer [" Intelligent Assistant Layer "]
        BOT[" EBank Bot Service (:8083)\n(Spring AI Agent + MCP Client) "]
        LLM[" Ollama (Qwen 3.5)\n/ OpenAI / Groq / Gemini "]
    end

    subgraph CoreServices [" Core Banking Microservices (MCP Servers) "]
        CS[" Customer Service (:8081)\n• REST API + Flyway + MCP (/mcp) "]
        BS[" EBank Service (:8082)\n• Accounts, Transfers, Spring Batch Statements\n• Flyway + Resilience4j + MCP (/mcp) "]
        CR[" Credit Service (:8084)\n• Credit Requests & Decisions\n• Flyway + MCP (/mcp) "]
        AN[" Analytics Service (:8085)\n• Kafka Consumer / Analytics "]
    end

    subgraph Storage [" Data Layer (PostgreSQL 16) "]
        PG[(" PostgreSQL (:5432)\n• customer_db\n• ebank_db\n• credit_db\n• keycloak_db ")]
    end

    %% Auth & Edge
    U1 -->|OIDC / OAuth2 + OTP| KC
    U1 -->|Bearer JWT| GW
    GW -->|Route| CS & BS & CR & AN & BOT
    GW & CS & BS & CR & AN & BOT -.->|Register| EUK
    CS & BS & CR & AN & BOT & GW -.->|Fetch Config| CFG

    %% Inter-service & DB
    BS -->|OpenFeign + Resilience4j| CS
    CS & BS & CR & KC --> PG

    %% Events & Observability
    BS & CR -->|Publish Events| KF
    KF -->|Consume| AN & BOT
    BOT -->|Send Alerts| MAIL & TG
    GW & CS & BS & CR & AN & BOT -.->|Spans| ZP

    %% AI & Bots
    TG -->|Polling| BOT
    DC -->|JDA| BOT
    BOT <-->|Prompts| LLM
    BOT -->|MCP Streamable HTTP /mcp| CS & BS & CR
```

</details>

---

## 🧩 Ecosystem & Services Catalog

| Component | Port | Technology | Description | Key Features |
| :--- | :---: | :--- | :--- | :--- |
| **`angular-front`** | `4200` / `80` | Angular 22, Nginx, Tailwind, Bootstrap 5, Chart.js | Modern Web Portal | Keycloak login/OTP, Advisor & Client dashboards, accounts, transfers, batch statements, credit requests, notifications, live AI chat streaming. |
| **`discovery-service`** | `8761` | Netflix Eureka Server | Service Registry | Centralized service registry and health monitoring. |
| **`config-service`** | `9999` | Spring Cloud Config Server | Centralized Config | Serves native `config-repo` properties to all microservices. |
| **`gateway-service`** | `5555` | Spring Cloud Gateway | Reactive API Gateway | Dynamic discovery routing, JWT validation, global CORS. |
| **`customer-service`** | `8081` | Spring Boot, JPA, Flyway, PostgreSQL | Customer Management & MCP | Customer CRUD, Flyway migrations, PostgreSQL persistence, MCP server (`/mcp`). |
| **`ebank-service`** | `8082` | Spring Boot, Spring Batch, OpenFeign, Resilience4j, Kafka, Flyway, PostgreSQL | Core Banking & MCP | Current/Savings accounts, transfers, operation history, Spring Batch statements, Resilience4j circuit breaker, Kafka producer, MCP server (`/mcp`). |
| **`credit-service`** | `8084` | Spring Boot, JPA, Flyway, Kafka, PostgreSQL | Credit Management & MCP | Credit requests, advisor approval workflow, Flyway migrations, Kafka events, MCP server (`/mcp`). |
| **`analytics-service`** | `8085` | Spring Boot, Kafka | Banking Analytics | Consumes banking & credit events for real-time analytics. |
| **`ebank-bot`** | `8083` | Spring AI, MCP Client, Mail, Kafka | AI Assistant & Notifications | Spring AI agent, MCP Client, reactive `/chatStream`, Telegram & Discord bots, email/Telegram alerts. |

---

## 💻 Angular Web Application

The `angular-front` application is built with Angular 22 standalone components, `keycloak-js`, `chart.js`, `ngx-markdown`, and Tailwind/Bootstrap:

- **Authentication & Security (`keycloak-js`)**: Login with custom Keycloak theme (`flowbank-nexus`), OTP two-factor authentication, role-based views (Client vs. Advisor/*Conseiller*), and user profile management.
- **Advisor Dashboard & Customer Management**: Analytics overview (`Chart.js`) and full customer directory management.
- **Accounts, Transfers & History**: Account inspection, funds transfer (*virement*), and paginated transfer/operation history.
- **Bank Statements (*Relevés*)**: Individual account statement view, batch statement generation (*batch relevés*), and detailed statement breakdown.
- **Credit Requests**: Submit and track credit applications with real-time status updates.
- **Real-Time Notifications & AI Chat**: In-app Angular notifications, plus `/bot` streaming AI chat (`chatStream` with progressive `HttpEventType.DownloadProgress` and `ngx-markdown`).

---

## 🤖 Model Context Protocol (MCP) & AI Integration

FlowBank-Nexus leverages **Spring AI** and the **Model Context Protocol (MCP)** specification over **Streamable HTTP** (`customer-service`, `ebank-service`, and `credit-service` each expose `/mcp`):

- **`customer-service` (`http://localhost:8081/mcp`)**: Customer lookup and creation tools.
- **`ebank-service` (`http://localhost:8082/mcp`)**: Account retrieval, balance inspection, and account creation tools.
- **`credit-service` (`http://localhost:8084/mcp`)**: Credit request inspection and management tools.
- **`ebank-bot` (`http://localhost:8083`)**: Connects to all three MCP servers, maintains session-scoped `ChatMemory`, and exposes both synchronous (`GET /chat`) and reactive streaming (`GET /chatStream`) endpoints.

---

## 📡 Event-Driven Architecture, Notifications & Observability

- **Apache Kafka (KRaft)**: `ebank-service` and `credit-service` publish domain events to `bank-operations-events` and `credit-decisions-events`.
- **Multi-Channel Notifications**: Operations and credit decisions trigger notifications across **Angular UI**, **Email** (via **Mailpit** in local dev or **Gmail SMTP**), and **Telegram**.
- **Distributed Tracing (Zipkin)**: Every HTTP request, Feign call, MCP tool call, and Kafka event is traced end-to-end in **Zipkin** (`http://localhost:9411`), making it easy to inspect healthy flows and pinpoint failures across microservices and bots.

---

## 💬 Multi-Channel Bot Interfaces

- **Angular Web Chat**: Embedded streaming AI interface with Markdown & KaTeX rendering (`http://localhost:4200/bot`).
- **Telegram Bot**: Multimodal support (text & images) + real-time banking & credit notifications.
- **Discord Bot**: Real-time channel and DM interaction via JDA (`@DiscordMapping`).
- **REST & Streaming APIs**: `GET /chat?query=...` and `GET /chatStream?query=...` (directly on `:8083` or via Gateway `:5555/EBANK-BOT/...`).

---

## 🛠 Technology Stack

- **Backend**: Java 21, Spring Boot 3.4+ / 4.x, Spring Cloud 2025.1.3 (Config, Eureka, Gateway, OpenFeign, Resilience4j Circuit Breaker), Spring Batch, Spring Security OAuth2 Resource Server, Spring Data JPA.
- **AI & Bots**: Spring AI (MCP Client & Server WebMVC, Ollama / OpenAI / Groq / Gemini), Project Reactor (`Flux<String>`), Telegram Bots API, Discord JDA.
- **Data, Migrations, Messaging & IAM**: PostgreSQL 16, Flyway, Apache Kafka 3.9 (KRaft), Keycloak 26, Mailpit / SMTP.
- **Observability & Docs**: Zipkin, Spring Boot Actuator, SpringDoc OpenAPI (Swagger UI).
- **Frontend**: Angular 22, TypeScript, Tailwind CSS, Bootstrap 5, Chart.js, `keycloak-js`, `ngx-markdown`, RxJS, Nginx (Docker).
- **Containerization**: Docker & Docker Compose.

---

## ⚙️ Prerequisites & Environment Setup

1. **Docker & Docker Compose** (recommended for running the full stack: PostgreSQL, Keycloak, Kafka, Zipkin, and all microservices).
2. **Java 21 (JDK)** and **Node.js (v20+) / npm** (if running services locally).
3. **Ollama** running locally with the configured model:
   ```bash
   ollama run qwen3.5:4b
   ```
4. **Environment Variables**: Copy `.env.example` to `.env` and fill in your credentials and tokens:
   ```bash
   cp .env.example .env
   ```

---

## 🚀 Getting Started

### Option 1: Run Full Stack with Docker Compose (Recommended)

```bash
# 1. Configure environment variables
cp .env.example .env

# 2. Build and start all infrastructure, microservices, and Angular frontend
docker compose up -d --build
```

### Option 2: Run Infrastructure in Docker & Microservices Locally

Start the infrastructure containers (`postgres`, `keycloak`, `kafka`, `zipkin`) first:
```bash
docker compose up -d postgres keycloak kafka zipkin
```
Then start the Spring Boot services in order:
1. `discovery-service` (`./mvnw spring-boot:run`) — `:8761`
2. `config-service` (`./mvnw spring-boot:run`) — `:9999`
3. `customer-service`, `ebank-service`, `credit-service`, `analytics-service` — `:8081`, `:8082`, `:8084`, `:8085`
4. `ebank-bot` — `:8083`
5. `gateway-service` — `:5555`
6. `angular-front` (`npm install && npm start`) — `:4200`

---

## 🔗 Endpoints & Dashboards

| Service / Interface | URL | Purpose |
| :--- | :--- | :--- |
| **Angular Web App (Local / Docker)** | `http://localhost:4200` / `http://localhost:80` | Web portal (Dashboard, Accounts, Transfers, Credit, AI Chat) |
| **Keycloak Admin & Auth** | `http://localhost:8180` | Identity & Access Management (`flowbank-realm`) |
| **Eureka Registry Dashboard** | `http://localhost:8761` | Monitor active microservice instances |
| **Config Server** | `http://localhost:9999` | Centralized Spring Cloud configuration |
| **API Gateway** | `http://localhost:5555` | Unified reverse proxy & dynamic routing |
| **Zipkin Tracing UI** | `http://localhost:9411` | Distributed tracing & error inspection |
| **Customer Service Swagger / MCP** | `http://localhost:8081/swagger-ui.html` / `/mcp` | Customer API & MCP Server |
| **EBank Service Swagger / MCP** | `http://localhost:8082/swagger-ui.html` / `/mcp` | EBank API & MCP Server |
| **Credit Service Swagger / MCP** | `http://localhost:8084/swagger-ui.html` / `/mcp` | Credit API & MCP Server |
| **Analytics Service** | `http://localhost:8085` | Real-time Kafka analytics service |
| **EBank Bot Chat / Stream** | `http://localhost:8083/chat` / `/chatStream` | AI Banking Assistant endpoints |

---

## 📸 Application Screenshots & Verification (V2)

### 1. Security & Identity (Keycloak + OTP + Profile)

- **Keycloak Login (Custom `flowbank-nexus` Theme)**:

![Keycloak Login](screens/v2/login.png)

- **OTP Two-Factor Authentication**:

![OTP Verification](screens/v2/otp.png)

- **User Profile**:

![User Profile](screens/v2/profil.png)

---

### 2. Advisor Dashboard, Customers & Accounts

- **Advisor Dashboard (*Tableau de bord Conseiller*)**:

![Advisor Dashboard](screens/v2/dashborad%20conseiller.png)

- **Customers Management**:

![Customers View](screens/v2/client.png)

- **Bank Accounts Overview**:

![Accounts View](screens/v2/accounts.png)

---

### 3. Transfers, Bank Statements (*Relevés*) & Credit Requests

- **Funds Transfer (*Virement*)**:

![Transfer Form](screens/v2/virement.png)

- **Transfer History (*Historique des virements*)**:

![Transfer History](screens/v2/historique%20virement.png)

- **Account Statement (*Relevé d'un compte*)**:

![Account Statement](screens/v2/releve%20d'un%20compte.png)

- **Batch Statements Generation (*Batch Relevés*)**:

![Batch Statements](screens/v2/batch%20releves.png)

- **Statement Details (*Détail du relevé*)**:

![Statement Details](screens/v2/detail%20releve.png)

- **Credit Request (*Demande de crédit*)**:

![Credit Request](screens/v2/demande%20credit.png)

---

### 4. Multi-Channel Notifications (Angular, Email / Mailpit, Telegram)

- **Angular In-App Notification**:

![Angular Notification](screens/v2/notif%20angular.png)

- **Email Notification (Mailpit)**:

![Mailpit Notification](screens/v2/notification%20mailpit.png)

- **Email Notification (SMTP / Gmail)**:

![Email Notification](screens/v2/notif%20mail.jpeg)

- **Telegram Notification**:

![Telegram Notification](screens/v2/notif%20telegram.jpeg)

---

### 5. Telegram Bot Interactions (V2)

| | | |
| :---: | :---: | :---: |
| ![Telegram Bot 1](screens/v2/telegram/WhatsApp%20Image%202026-12-22%20at%2001.29.05.jpeg) | ![Telegram Bot 2](screens/v2/telegram/WhatsApp%20Image%202026-12-22%20at%2001.29.05%20(1).jpeg) | ![Telegram Bot 3](screens/v2/telegram/WhatsApp%20Image%202026-12-22%20at%2001.29.05%20(2).jpeg) |
| ![Telegram Bot 4](screens/v2/telegram/WhatsApp%20Image%202026-12-27%20at%2014.18.20.jpeg) | ![Telegram Bot 5](screens/v2/telegram/WhatsApp%20Image%202026-12-27%20at%2014.21.59.jpeg) | |

---

### 6. Distributed Observability & Tracing (Zipkin)

- **Validated End-to-End Trace**:

![Zipkin Validated Trace](screens/v2/observabilite%20zipkin%20valid%C3%A9e.png)

- **Credit Request Error Trace in Zipkin**:

![Zipkin Credit Request Error](screens/v2/zipkin%20erreur%20demande%20credit.png)

- **EBank Bot Error Trace (Credit Request)**:

![Zipkin EBank Bot Error](screens/v2/zipkin%20erreur%20demande%20credit%20(ebank%20bot%20erreur).png)

- **Telegram Bot Error Context**:

![Telegram Error Context](screens/v2/zipkin%20erreur%20demande%20credit%20(telegram%20erreur).jpeg)

---

## 🗂 Previous Screenshots (V1)

<details>
<summary>Click to expand V1 verification screenshots (Eureka, Swagger, Angular V1, Telegram & Discord)</summary>

- **Eureka Service Registry**:

![Eureka Service Registry](screens/eureka%20test.png)

- **Angular Accounts List & ChatStream**:

![Angular Accounts List](screens/test%20getAllAccounts%20angular.png)
![Angular ChatStream with Loading Interceptor](screens/test%20angular%20chatStream%20ebank-bot%20avec%20interceptor.png)

- **Swagger UI (`customer-service`, `ebank-service`, `ebank-bot`)**:

![Swagger Customer Service getAllCustomers](screens/test%20swagger%20getAll%20customers.png)
![Swagger EBank Service getAllBankAccounts](screens/test%20swagger%20getAll%20accounts.png)
![Swagger EBank Bot Chat Endpoint](screens/test%20ebankchatbot.png)

- **Telegram & Discord Bots**:

![Telegram EbankBot Test](screens/test%20telegram%20ebank%20bot.png)
![Discord EbankBot Test](screens/test%20discord%20ebank%20bot.png)

</details>

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
