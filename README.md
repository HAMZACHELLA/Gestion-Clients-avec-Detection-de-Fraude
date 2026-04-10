# Plateforme Full-Stack Microservices

Ce projet est une application full-stack basee sur des microservices pour :

- l'authentification
- la gestion des clients
- l'analyse de fraude

Le frontend est developpe avec Angular 21, et le backend est construit avec Spring Boot autour d'une API Gateway.

## Vue d'ensemble

Le projet suit un flux simple :

1. Le frontend Angular envoie les requetes vers l'API Gateway.
2. L'API Gateway redirige les appels vers les bons services.
3. `auth-service` gere le login, la validation JWT et l'inscription.
4. `Clients-Service` gere les operations CRUD sur les clients.
5. `Analytics-Service` consomme les evenements Kafka et expose les resultats de fraude.

## Structure du projet

```text
Full-Stack Microservices/
|-- Frontend/
`-- Clients-managment/
    |-- api-gateway/
    |-- auth-service/
    |-- Clients-Service/
    |-- Analytics-Service/
    |-- infrastructure/
    `-- compose.yaml
```

## Backend

### API Gateway

Le gateway centralise les appels du frontend et route vers :

- `/auth/**`
- `/api/customers/**`
- `/api/analytics/accounts/**`

Il applique aussi la validation JWT sur les routes protegees.

### Auth Service

Ce service gere :

- le login
- la validation du token JWT
- l'inscription

Endpoints visibles dans le projet :

- `POST /auth/login`
- `GET /auth/validate`
- `POST /auth/auth/register`

### Clients Service

Ce service gere :

- la creation de clients
- la modification de clients
- la suppression de clients
- la recuperation de la liste des clients

Endpoints visibles :

- `GET /api/customers`
- `POST /api/customers/create`
- `PUT /api/customers/update/{id}`
- `DELETE /api/customers/{id}`

### Analytics Service

Ce service gere la detection de fraude a partir des evenements recus via Kafka.

Il expose :

- `GET /api/analytics/accounts/fraud`
- `GET /api/analytics/accounts/passed`

Regles visibles dans le code :

- verification du format d'email
- detection d'emails jetables
- detection de patterns suspects dans l'email
- detection de noms suspects

## Frontend Angular

Le frontend se trouve dans `Frontend/`.

Il est base sur :

- Angular 21
- TypeScript
- RxJS
- Tailwind CSS
- PostCSS

Version actuellement resolue dans le projet :

- Angular `21.2.1`

### Ce que fait le frontend

Le frontend permet :

- de se connecter
- de s'inscrire
- d'afficher un dashboard admin
- de gerer les clients
- d'afficher les resultats d'analyse de fraude

### Architecture frontend

Le frontend utilise :

- des composants standalone
- Angular Router
- un `authGuard` pour proteger `/admin`
- un `adminDataResolver` pour precharger certaines donnees
- un interceptor JWT pour envoyer `Authorization: Bearer <token>`
- des formulaires reactifs pour login et register

### Pages principales

- `/login`
- `/register`
- `/admin/dashboard`
- `/admin/customers`
- `/admin/analytics`

### Organisation du code frontend

- `src/app/core` : services, guards, interceptor, modeles
- `src/app/features/auth` : login et register
- `src/app/features/admin` : dashboard, customers, analytics
- `src/app/shared` : layout, navbar, sidebar
- `src/environments` : configuration d'environnement

### Communication avec le backend

Le frontend utilise la gateway avec la base URL :

- `http://localhost:4004`

## Technologies principales

### Frontend

- Angular 21
- TypeScript
- RxJS
- Tailwind CSS

### Backend

- Java 17
- Spring Boot
- Spring Cloud Gateway
- Spring Security
- Spring Data JPA
- Kafka
- PostgreSQL

### Outillage

- Docker
- Docker Compose
- AWS CDK
- LocalStack

## Execution locale

### Backend

Depuis `Clients-managment/` :

```bash
docker compose up --build
```

### Frontend

Depuis `Frontend/` :

```bash
npm install
npm start
```

## Resume

Ce projet montre une architecture full-stack simple basee sur :

- un frontend Angular 21
- une API Gateway
- des microservices Spring Boot
- une authentification JWT
- la gestion des clients
- une analyse de fraude avec Kafka
