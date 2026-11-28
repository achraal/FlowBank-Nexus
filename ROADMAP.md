# 🚀 FlowBank-Nexus — Feuille de Route & Spécifications d'Évolution

Ce document consigne les évolutions architecturales, fonctionnelles et techniques pour hisser **FlowBank-Nexus** au rang de plateforme e-banking distribuée de niveau production.

---

## 🏛 1. Architecture Cible Globale

```mermaid
flowchart TB
    subgraph Clients [" Canaux Clients & Bots "]
        ANG[" Angular 22 Portal (:4200)\n(Keycloak Auth + Streaming) "]
        TG[" Telegram Bot "]
        DC[" Discord Bot "]
    end

    subgraph Security [" Sécurité & Identités "]
        KC[" Keycloak Server (:8080)\n(OpenID Connect / OAuth2 / JWT) "]
    end

    subgraph Edge [" Edge & Gouvernance "]
        GW[" API Gateway (:5555)\n(TokenRelay + RateLimiter + CORS) "]
        EUK[" Eureka Discovery (:8761) "]
    end

    subgraph EventStream [" Événements & Asynchrone "]
        KF[" Apache Kafka Broker (:9092)\n• transaction-events\n• audit-log\n• notifications "]
    end

    subgraph AIService [" Agent Intelligent & RAG "]
        BOT[" EBank Bot (:8083)\n(Spring AI + MCP Client) "]
        VEC[(" Vector Store\n(pgvector / Qdrant)\nFAQ, Tarifs, CGU ")]
        LLM[" Ollama / Groq / OpenAI "]
    end

    subgraph CoreServices [" Services Métier (MCP Servers) "]
        CS[" Customer Service (:8081)\n(PostgreSQL) "]
        BS[" EBank Service (:8082)\n(Comptes & Opérations - PostgreSQL) "]
        NS[" Notification Service (Optionnel)\n(Consumer Kafka -> Email/SMS) "]
    end

    %% Relations
    ANG -->|Authentification| KC
    ANG -->|Requêtes sécurisées + Bearer JWT| GW
    GW --> CS & BS & BOT
    GW -.-> EUK

    BS -->|Événement de transaction| KF
    KF --> NS
    KF --> BOT

    BOT -->|MCP Streamable HTTP| CS
    BOT -->|MCP Streamable HTTP| BS
    BOT <-->|Embedding & Recherche Sémantique| VEC
    BOT <--> LLM
```

---

## 🧠 2. Focus IA : Intégration du RAG (Retrieval-Augmented Generation)

### Objectif
Permettre à l'assistant bancaire (`ebank-bot`) de répondre avec précision aux questions réglementaires, tarifaires et contractuelles de la banque (taux de crédit, frais de tenue de compte, plafonds de carte, démarches administratives) sans hallucination, en s'appuyant sur des documents officiels.

### Architecture Technique RAG avec Spring AI
1. **Base Vectorielle (Vector Store)** :
   - Choix recommandé : **pgvector** (extension PostgreSQL) ou **Qdrant / Chroma** en conteneur Docker.
2. **Pipeline d'ingestion documentaire (ETL)** :
   - **Lecture** : Utilisation de `PagePdfDocumentReader` ou `TikaDocumentReader` pour ingérer les documents PDF/Markdown (ex: `conditions_generales.pdf`, `tarifs_2026.pdf`).
   - **Découpage (Splitting)** : Découpage sémantique via `TokenTextSplitter(chunkSize: 800, minChunkSizeChars: 100)`.
   - **Vectorisation (Embeddings)** : Utilisation d'un modèle d'embedding local (`all-minilm` / `nomic-embed-text` via Ollama) ou OpenAI (`text-embedding-3-small`).
   - **Stockage** : Indexation des vecteurs et métadonnées dans le Vector Store.
3. **Advisors Spring AI dans `EbankAIAgent`** :
   - Ajout du `QuestionAnswerAdvisor(vectorStore, SearchRequest.defaults().withTopK(3))` au `ChatClient`.
   - Lors d'une question, Spring AI effectue une recherche de similarité cosine, injecte les extraits documentaires pertinents dans le prompt système avant d'appeler le LLM.

### Amélioration du Chat Memory (Multi-Utilisateurs)
- Remplacer l'identifiant statique `session-utilisateur-1` par une injection dynamique du `conversation_id` extrait :
  - Du token JWT Keycloak (`preferred_username` ou `sub`) pour les utilisateurs connectés.
  - Du `chatId` Telegram / `channelId` Discord pour les bots de messagerie.

### Outils MCP Sécurisés & Human-in-the-Loop
- Définir des outils d'action bancaire : `@McpTool transferMoney(fromId, toId, amount)`.
- Implémenter une barrière de validation (Human-in-the-loop) : le bot demande explicitement : *"Confirmez-vous le virement de X € vers le compte Y ?"* avant exécution.

---

## 💳 3. Core Banking & Persistance Relationnelle

### Entité Opération (`AccountOperation`)
Actuellement, les comptes n'ont pas d'historique de débits/crédits.
* **Modèle de données** :
  - `id` (UUID ou Long auto-incrémenté)
  - `operationDate` (Timestamp)
  - `amount` (Double)
  - `type` (Enum: `DEBIT`, `CREDIT`)
  - `description` (Virement émis, Prélèvement, Dépôt, etc.)
  - Relation `@ManyToOne` vers `BankAccount`.
* **Services Métier Transactionnels (`@Transactional`)** :
  - `debit(accountId, amount, description)` : vérifie le solde et les plafonds/découverts.
  - `credit(accountId, amount, description)`.
  - `transfer(sourceAccountId, destinationAccountId, amount)` : exécute débit + crédit de manière atomique.
* **Pagination & Historique** :
  - Endpoint `GET /accounts/{id}/operations?page=0&size=10` avec DTO enrichi (`AccountHistoryDTO`).

### Spécialisation des Comptes
- **Compte Courant (`CurrentAccount`)** : ajout de l'attribut `overdraft` (découvert autorisé).
- **Compte Épargne (`SavingAccount`)** : ajout de l'attribut `interestRate` (taux d'intérêt).

### Persistance Robuste
- Migration de H2 vers **PostgreSQL** ou **MySQL**.
- Intégration de **Flyway** pour gérer les migrations de schémas (`V1__init_schema.sql`, `V2__add_operations.sql`).

---

## 🔒 4. Sécurité & Gestion des Accès (Keycloak & OAuth2)

### Architecture d'Authentification
- **Keycloak** comme serveur d'identité centralisé (Realm: `flowbank-realm`).
- **Spring Cloud Gateway** configuré comme client OAuth2 et serveur de ressources :
  - Filtre `TokenRelay` pour propager le Bearer Token JWT vers `customer-service`, `ebank-service` et `ebank-bot`.
- **Contrôle d'accès basé sur les rôles (RBAC)** :
  - `ROLE_ADMIN` : création/suppression de clients et comptes.
  - `ROLE_CUSTOMER` : consultation limitée à ses propres comptes et exécution de virements.
  - `ROLE_AGENT` : support client via le chatbot.

### Intégration Angular
- Intégration de la librairie officielle `keycloak-angular` :
  - Initialisation au démarrage de l'app via `APP_INITIALIZER`.
  - Protection des routes via des `AuthGuard`.
  - Intercepteur HTTP automatique pour injecter `Authorization: Bearer <token>` sur chaque requête API vers la Gateway.

---

## 💻 5. Évolutions du Frontend Angular

1. **Module Clients (`/customers`)** :
   - Table réactive avec recherche en temps réel et pagination.
   - Formulaire modal pour l'ajout et l'édition de client avec validation.
2. **Page Détail du Compte & Historique (`/accounts/:id`)** :
   - Vue du solde en temps réel.
   - Tableau paginé des opérations (débits en rouge, crédits en vert).
   - Filtre par plage de dates et type d'opération.
3. **Module de Virement Bancaire (`/transfer`)** :
   - Formulaire réactif avec validation dynamique (contrôle que le compte émetteur a un solde suffisant).
   - Accusé de réception avec génération d'un reçu téléchargeable.
4. **Tableau de Bord Financier (Analytics)** :
   - Intégration de graphiques (`Chart.js` ou `ApexCharts`) pour visualiser l'historique des dépenses et rentrées d'argent.
5. **Export PDF** :
   - Bouton d'exportation pour télécharger un Relevé d'Identité Bancaire (RIB) ou un relevé d'opérations mensuel.

---

## ⚙️ 6. DevOps, Résilience & Observabilité

### 1. Conteneurisation & Docker Compose
- Création d'un fichier `docker-compose.yml` complet orchestrant :
  - `discovery-service`
  - `gateway-service`
  - `customer-service`
  - `ebank-service`
  - `ebank-bot`
  - `angular-front`
  - `postgres-db` (avec extension pgvector)
  - `keycloak`
  - `kafka` + `zookeeper` / `kraft`
  - `ollama`

### 2. Traçabilité Distribuée (Distributed Tracing)
- Ajout de `micrometer-tracing-bridge-brave` et `zipkin-reporter-brave` sur chaque microservice.
- Visualisation dans l'interface **Zipkin** du parcours d'une requête complète :
  $$\text{Angular} \xrightarrow{} \text{Gateway} \xrightarrow{} \text{EBank-Bot (MCP)} \xrightarrow{} \text{EBank-Service} \xrightarrow{} \text{Customer-Service}$$

### 3. Résilience avec Resilience4j
- **Circuit Breaker** sur les appels OpenFeign (ex: si `customer-service` est indisponible, renvoyer une réponse dégradée sans planter `ebank-service`).
- **Rate Limiter** sur la Gateway pour protéger l'API contre le spam de requêtes.