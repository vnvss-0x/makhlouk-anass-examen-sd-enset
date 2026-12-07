# Examen Systèmes Distribués Agentiques — ENSET

**Étudiant : Anass Makhlouk** · Pr. Mohamed YOUSSFI

POC d'une application bancaire permettant aux clients de gérer leurs **bénéficiaires** et leurs **virements**,
avec un **assistant conversationnel** connecté aux micro-services via **MCP**.
Architecture micro-services, patterns **CQRS** et **Event Sourcing** (Axon Framework + Axon Server).

## Modules Maven

| Module | Port | Rôle | Stack |
|---|---|---|---|
| `config-service` | 8888 | Configuration centralisée (`config-repo/`) | Spring Cloud Config |
| `discovery-service` | 8761 | Enregistrement / découverte | Eureka Server |
| `gateway-service` | 9999 | Passerelle API réactive, routage `/<service>/**` | Spring Cloud Gateway (WebFlux) |
| `beneficiary-service` | 8081 | Gestion des bénéficiaires (CQRS / ES) | Spring Boot 3.5, Axon 4.12, H2 |
| `transfer-service` | 8082 | Gestion des virements (CQRS / ES) | Spring Boot 3.5, Axon 4.12, H2 |
| `mcp-server-service` | 8085 | Serveur MCP : outils de lecture sur les services métier | Spring AI 2 MCP Server (Streamable HTTP) |
| `chat-bot-service` | 8084 | Assistant conversationnel (client MCP + LLM OpenAI) | Spring AI 2, Spring Boot 4 |
| `frontend` | 3000 | Interface web | React 19 + Vite |
| Axon Server | 8024 / 8124 | Bus de messages (commandes, événements, requêtes) + Event Store | AxonIQ |

> Spring AI 2 (MCP) exige Spring Boot 4, alors qu'Axon 4 tourne sur Spring Boot 3 : les services Axon et les services IA
> sont donc des modules séparés. Le serveur MCP n'appelle que la **partie lecture** (`/queries/**`) des services métier.

## 1. Architecture technique

```mermaid
flowchart LR
    U[Navigateur / Mobile] --> F[Frontend React :3000]
    F -->|HTTP| G[Gateway :9999<br/>Spring Cloud Gateway réactif]
    G -->|/beneficiary-service/**| B[beneficiary-service]
    G -->|/transfer-service/**| T[transfer-service]
    G -->|/chat-bot-service/**| C[chat-bot-service]
    C -->|MCP Streamable HTTP| M[mcp-server-service]
    C -->|API| LLM[(OpenAI)]
    M -->|REST lb:// queries| B
    M -->|REST lb:// queries| T
    B <-->|commandes / événements / requêtes| AX[(Axon Server<br/>Event Store + Bus)]
    T <-->|commandes / événements / requêtes| AX
    B --- HB[(H2 read model)]
    T --- HT[(H2 read model)]
    subgraph Services techniques
      CS[config-service :8888]
      DS[discovery-service Eureka :8761]
    end
    B & T & M & C & G -. config .-> CS
    B & T & M & C & G -. register .-> DS
```

Chaque service métier est découpé en :
- **Côté commande** : `Controller → CommandGateway → Aggregate (@CommandHandler)` ; l'agrégat valide les règles
  métier puis émet un événement (`apply`), stocké dans l'Event Store d'Axon Server. L'état de l'agrégat est
  reconstruit à partir de ses événements (`@EventSourcingHandler`) : **Event Sourcing**.
- **Côté requête** : une projection (`@EventHandler`) maintient un modèle de lecture JPA (H2) ; les requêtes
  passent par `QueryGateway → @QueryHandler` : **CQRS**.
- `GET /commands/<x>/{id}/events` rejoue le flux d'événements d'un agrégat depuis l'Event Store.

## 2. Diagramme de classes global

```mermaid
classDiagram
    direction LR
    class PersonType { <<enum>> PHYSIQUE; MORALE }
    class TransferType { <<enum>> NORMAL; INSTANTANE }
    class TransferStatus { <<enum>> PENDING; EXECUTED; REJECTED; CANCELED; +canMoveTo(next) bool }

    class BeneficiaryAggregate {
      -String id
      +BeneficiaryAggregate(CreateBeneficiaryCommand)
      +handle(UpdateBeneficiaryCommand)
      +handle(DeleteBeneficiaryCommand)
      -ribIsValid(rib) bool
    }
    class Beneficiary {
      <<Entity>>
      String id
      String nom
      String prenom
      String rib
      PersonType type
    }
    class TransferAggregate {
      -String id
      -TransferStatus status
      +TransferAggregate(CreateTransferCommand)
      +handle(ChangeTransferStatusCommand)
      -balanceCovers(rib, amount) bool
    }
    class Transfer {
      <<Entity>>
      String id
      String beneficiaryId
      String sourceRib
      double amount
      String description
      LocalDate date
      TransferType type
      TransferStatus status
    }
    class BeneficiaryProjection { +on(events) +handle(queries) }
    class TransferProjection { +on(events) +handle(queries) }
    class BankReadTools { <<MCP tools>> +listBeneficiaries(keyword) +getBeneficiary(id) +listTransfers(beneficiaryId, status) +getTransfer(id) }
    class ChatController { +chat(ChatRequest) ChatResponse +tools() }

    BeneficiaryAggregate ..> BeneficiaryProjection : BeneficiaryCreated/Updated/DeletedEvent
    BeneficiaryProjection --> Beneficiary
    TransferAggregate ..> TransferProjection : TransferCreatedEvent, TransferStatusChangedEvent
    TransferProjection --> Transfer
    Beneficiary --> PersonType
    Transfer --> TransferType
    Transfer --> TransferStatus
    Transfer "*" --> "1" Beneficiary : beneficiaryId
    ChatController ..> BankReadTools : MCP
    BankReadTools ..> Beneficiary : lecture
    BankReadTools ..> Transfer : lecture
```

## 3. Service des bénéficiaires

Règles vérifiées par `BeneficiaryAggregate` à la création et à la modification :
- nom obligatoire, type de personne obligatoire (`PHYSIQUE` / `MORALE`) ;
- **RIB valide**. La méthode privée `ribIsValid` simule la réponse du service REST de validation :
  RIB marocain de 24 chiffres (banque 3 + ville 3 + compte 16 + clé 2) valide si le nombre de 24 chiffres est
  divisible par 97 (clé RIB). Exemples valides : `011780000001234567890187`, `230780000009876543210060`.

API (via la gateway, préfixe `http://localhost:9999/beneficiary-service`) :

| Méthode | URL | |
|---|---|---|
| POST | `/commands/beneficiaries` | créer `{nom, prenom, rib, type}` |
| PUT | `/commands/beneficiaries/{id}` | modifier |
| DELETE | `/commands/beneficiaries/{id}` | supprimer |
| GET | `/commands/beneficiaries/{id}/events` | flux d'événements (Event Store) |
| GET | `/queries/beneficiaries[?keyword=]` | lister / rechercher |
| GET | `/queries/beneficiaries/{id}` | détail |

## 4. Service des virements

Règles vérifiées par `TransferAggregate` :
- montant **strictement supérieur à 100 DH** ;
- **solde du compte source suffisant** : la méthode privée `balanceCovers` simule le service des comptes
  (solde simulé de 50 000 DH) ;
- tout virement est créé à l'état `PENDING`, avec la date du jour.

Transitions d'état autorisées (`TransferStatus.canMoveTo`) :

```mermaid
stateDiagram-v2
    [*] --> PENDING : CreateTransferCommand
    PENDING --> EXECUTED
    PENDING --> REJECTED
    PENDING --> CANCELED
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

Toute autre transition lève `IllegalStateException` (HTTP 400).

| Méthode | URL (préfixe `/transfer-service`) | |
|---|---|---|
| POST | `/commands/transfers` | créer `{beneficiaryId, sourceRib, amount, description, type}` |
| PUT | `/commands/transfers/{id}/status` | changer l'état `{status}` |
| GET | `/commands/transfers/{id}/events` | flux d'événements |
| GET | `/queries/transfers[?beneficiaryId=&status=]` | lister / filtrer |
| GET | `/queries/transfers/{id}` | détail |

**Tests unitaires** (`AggregateTestFixture` d'Axon, `./mvnw test`) : 5 tests bénéficiaires (RIB valide,
clé RIB fausse, longueur, nom manquant, modification/suppression) et 10 tests virements (création PENDING,
montant ≤ 100, solde insuffisant, les 3 transitions autorisées depuis PENDING, refus de toute transition
depuis un état final).

## 5. Assistant conversationnel (MCP)

- `mcp-server-service` expose 4 outils MCP (`listBeneficiaries`, `getBeneficiary`, `listTransfers`, `getTransfer`)
  qui interrogent uniquement la partie **lecture** des services métier, découverts via Eureka (`RestClient @LoadBalanced`).
- `chat-bot-service` est un **client MCP** (Streamable HTTP) : il récupère les outils au démarrage et les donne au LLM
  (OpenAI via Spring AI) avec une mémoire de conversation. `POST /chat {conversationId?, message}`, `GET /chat/tools`.
- Clé API : variable d'environnement `OPENAI_API_KEY` (jamais commitée).

## 6. Services techniques

- **config-service** : Spring Cloud Config en mode `native`, fichiers dans `config-service/src/main/resources/config-repo`
  (`application.properties` commun + un fichier par service). Chaque service importe
  `spring.config.import=optional:configserver:http://localhost:8888`.
- **discovery-service** : Eureka Server ; tous les services s'y enregistrent.
- **gateway-service** : Spring Cloud Gateway réactif (WebFlux), routes dynamiques par découverte
  (`/beneficiary-service/**` → `lb://BENEFICIARY-SERVICE`, préfixe retiré), CORS global.

## 7. Interface web

React (Vite) dans `frontend/`. Toutes les requêtes passent par la gateway (`VITE_GATEWAY_URL`, défaut `http://localhost:9999`).
Pages : **Bénéficiaires** (CRUD + événements), **Virements** (création, changement d'état, événements), **Assistant** (chat).

## 8. DevOps

- Un `Dockerfile` par micro-service (image `eclipse-temurin:17-jre`) et pour le frontend (build Node puis Nginx).
- `docker-compose.yml` : Axon Server + tous les services + frontend.
- `.github/workflows/ci.yml` (GitHub Actions) : compilation et tests Maven, build du frontend, build des images
  Docker, puis push sur GitHub Container Registry à chaque push sur `main`.

### Lancer le projet

```bash
./mvnw package                 # compile + tests
export OPENAI_API_KEY=...      # pour le chatbot
docker compose up -d --build
```

Frontend : http://localhost:3000 · Eureka : http://localhost:8761 · Axon Server : http://localhost:8024 · Gateway : http://localhost:9999

Si les ports 8024/8124 sont déjà pris : `AXON_HTTP_PORT=8025 AXON_GRPC_PORT=8125 docker compose up -d`.

### Exemples de tests (curl via la gateway)

```bash
# Créer un bénéficiaire (RIB valide)
curl -X POST localhost:9999/beneficiary-service/commands/beneficiaries -H "Content-Type: application/json" \
  -d '{"nom":"Makhlouk","prenom":"Anass","rib":"011780000001234567890187","type":"PHYSIQUE"}'
# RIB invalide -> 400
curl -X POST localhost:9999/beneficiary-service/commands/beneficiaries -H "Content-Type: application/json" \
  -d '{"nom":"X","rib":"011780000001234567890188","type":"MORALE"}'
curl localhost:9999/beneficiary-service/queries/beneficiaries
# Virement (montant > 100)
curl -X POST localhost:9999/transfer-service/commands/transfers -H "Content-Type: application/json" \
  -d '{"beneficiaryId":"<id>","sourceRib":"230780000009876543210060","amount":1500,"description":"Loyer","type":"NORMAL"}'
curl -X PUT localhost:9999/transfer-service/commands/transfers/<id>/status -H "Content-Type: application/json" -d '{"status":"EXECUTED"}'
curl localhost:9999/transfer-service/commands/transfers/<id>/events
# Chatbot
curl -X POST localhost:9999/chat-bot-service/chat -H "Content-Type: application/json" -d '{"message":"Quels virements sont en attente ?"}'
```

## 9. Solution de sécurité proposée

**Authentification — OAuth2 / OpenID Connect avec Keycloak**
- Un realm `bank` dans Keycloak ; le frontend React est un client public utilisant *Authorization Code + PKCE*
  (`keycloak-js`), l'application mobile aussi. Le jeton d'accès est un **JWT** signé (RS256), à courte durée de vie,
  renouvelé par refresh token.
- La **gateway** est un *OAuth2 Resource Server* (`spring-boot-starter-oauth2-resource-server`) : elle vérifie la
  signature du JWT via le JWKS de Keycloak et rejette toute requête non authentifiée (401).
- Les micro-services sont aussi *Resource Servers* (défense en profondeur) : ils revérifient le JWT relayé par la
  gateway (`TokenRelay`), et ne sont pas exposés directement (seule la gateway publie un port).

**Contrôle d'accès**
- Rôles Keycloak `CLIENT`, `CONSEILLER`, `ADMIN` mappés en `ROLE_*` (`realm_access.roles`).
- Règles à la gateway (`/queries/**` : `CLIENT`; `/commands/**` : `CLIENT` pour ses propres données, `CONSEILLER`
  pour exécuter/rejeter un virement) et au niveau méthode (`@PreAuthorize`) dans les services.
- **Isolation des données** : l'identifiant du client (`sub` du JWT) est ajouté aux commandes ; l'agrégat refuse
  toute opération sur un bénéficiaire ou virement appartenant à un autre client.
- **Chatbot** : le serveur MCP n'expose que des outils de lecture ; le jeton de l'utilisateur est propagé jusqu'aux
  services (le LLM ne voit que les données de l'utilisateur), limitation de débit sur `/chat`, et aucune opération
  d'écriture sans confirmation explicite dans l'interface.

**Protection des communications**
- **TLS** partout : HTTPS sur la gateway (certificat public), **mTLS** entre services et vers Axon Server
  (certificats émis par une PKI interne / service mesh type Istio ou Linkerd sur Kubernetes).
- Axon Server en mode sécurisé (`axoniq.axonserver.accesscontrol.enabled=true`, jeton d'application par service).
- Eureka et config-service protégés (Basic auth / mTLS) et non exposés publiquement ; secrets (clés LLM, mots de
  passe BD) dans Kubernetes Secrets / Vault, jamais dans Git ; Spring Cloud Config avec chiffrement `{cipher}`.
- CORS limité à l'origine du frontend, en-têtes de sécurité (HSTS, CSP), limitation de débit (Redis RateLimiter)
  et journalisation d'audit : l'Event Store d'Axon fournit naturellement une trace immuable de toutes les opérations.
