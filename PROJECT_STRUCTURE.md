# Full-Stack Microservices Platform

This repository showcases a full-stack, production-style microservices platform built around authentication, client management, billing integration, and analytics. It combines an Angular 21 frontend with a Spring Boot backend organized as independent services behind an API gateway.

The project demonstrates more than basic CRUD. It includes secure API access with JWT, synchronous service-to-service communication with gRPC, asynchronous event-driven processing with Kafka, Docker-based local orchestration, and supporting infrastructure work with AWS CDK and LocalStack.

## Project Scope

- Frontend: Angular 21 admin dashboard for authentication, client operations, billing views, and analytics
- Backend: Spring Boot microservices with clear service boundaries
- Integration patterns: REST for external APIs, gRPC for internal billing calls, Kafka for event processing
- Data layer: PostgreSQL-backed services with isolated runtime concerns
- Delivery: Docker Compose for local environments and containerized service packaging

## Workspace Layout

```text
Full-Stack Microservices/
|-- Frontend/
|   |-- src/
|   |-- package.json
|   |-- angular.json
|   |-- tailwind.config.js
|   `-- tsconfig.json
|
`-- Clients-managment/
    |-- auth-service/
    |-- api-gateway/
    |-- Clients-Service/
    |-- Billing-Service/
    |-- Analytics-Service/
    |-- infrastructure/
    |-- compose.yaml
    |-- compose.debug.yaml
    `-- PROJECT_STRUCTURE.md
```

## Architecture Summary

The system is designed around a gateway-first microservices model:

1. The Angular frontend sends requests to the API Gateway.
2. The API Gateway applies routing and JWT validation.
3. Authentication is handled by `auth-service`.
4. Client CRUD operations are handled by `Clients-Service`.
5. `Clients-Service` calls `Billing-Service` over gRPC for billing account creation.
6. Registration and client events are published to Kafka.
7. `Analytics-Service` consumes those events, applies fraud rules, stores results, and exposes analytics endpoints.

This architecture shows both synchronous and asynchronous integration patterns inside one cohesive platform.

## Backend Services

### 1. API Gateway

Path: `Clients-managment/api-gateway`

Responsibilities:

- Acts as the single backend entry point for the frontend
- Routes requests to downstream services
- Enforces JWT validation for protected routes
- Centralizes cross-origin configuration and edge concerns

Key routes currently configured:

- `/auth/**` -> `auth-service`
- `/api/customers/**` -> `Clients-Service`
- `/api/analytics/accounts/**` -> `Analytics-Service`

Key implementation details:

- Spring Cloud Gateway
- Custom `JwtValidationGatewayFilterFactory`
- Centralized route configuration in `application.yml`

### 2. Auth Service

Path: `Clients-managment/auth-service`

Responsibilities:

- Authenticates users and issues JWT tokens
- Validates bearer tokens for downstream access control
- Publishes registration events to Kafka

Key capabilities:

- Login flow backed by Spring Security and JWT utilities
- Token validation endpoint used by the gateway flow
- Event publication through `UserRegisteredProducer`

Main responsibilities demonstrated in code:

- Controller-driven authentication endpoints
- Password verification with a `PasswordEncoder`
- JWT creation and validation with a dedicated utility layer

### 3. Clients Service

Path: `Clients-managment/Clients-Service`

Responsibilities:

- Core customer management service
- Owns client CRUD operations
- Bridges REST, Kafka, and gRPC in one service

Key capabilities:

- Customer CRUD endpoints
- DTO validation and validation groups
- Mapping between API contracts and domain models
- gRPC client integration with `Billing-Service`
- Kafka production of customer events
- Kafka consumption of registration events coming from `auth-service`

Why it matters:

This service is the center of the business workflow. It is where client onboarding, service orchestration, validation, and external integration come together.

### 4. Billing Service

Path: `Clients-managment/Billing-Service`

Responsibilities:

- Provides internal billing capabilities over gRPC
- Serves as a dedicated service boundary for billing concerns

Key capabilities:

- gRPC service implementation
- Protocol Buffers contract definition
- Internal billing account creation flow

Why it matters:

Using gRPC here shows an understanding of efficient internal communication where the frontend does not need direct access to the service.

### 5. Analytics Service

Path: `Clients-managment/Analytics-Service`

Responsibilities:

- Consumes events from Kafka
- Applies rule-based fraud detection
- Stores and exposes fraud review results

Key capabilities:

- Kafka event consumption
- Fraud evaluation through a pluggable rule model
- Separate endpoints for fraud and passed accounts
- Persistence of screening results

Current fraud rules include:

- Invalid email format detection
- Disposable email detection
- Bot-like email pattern detection
- Suspicious name detection

Why it matters:

This service shows event-driven design and domain-specific processing instead of treating analytics as just a reporting screen.

### 6. Infrastructure

Path: `Clients-managment/infrastructure`

Responsibilities:

- Supports local cloud experimentation and infrastructure work
- Uses AWS CDK and LocalStack-oriented setup

Why it matters:

Including infrastructure code shows awareness of deployment concerns, not just application code.

## Frontend Application

Path: `Frontend`

The frontend is an Angular 21 admin dashboard built to operate against the API Gateway and surface the main platform workflows in a single interface. The current workspace resolves Angular packages to `21.2.1`, with TypeScript `5.9.3`, RxJS `7.8.2`, Tailwind CSS `3.4.x`, PostCSS, and Autoprefixer.

### Frontend Stack

- Angular 21 standalone application architecture
- Angular CLI and Angular Devkit for build and serve workflows
- TypeScript with strict compiler and template checks
- RxJS for HTTP flows, caching, and route preloading
- Tailwind CSS with PostCSS and Autoprefixer for styling
- Zone.js for Angular runtime change detection

### Frontend Responsibilities

- User authentication
- Client management
- Billing-oriented views
- Analytics and fraud visibility
- Protected admin navigation

### Frontend Technical Design

- Bootstrapped through `bootstrapApplication` in `src/main.ts` instead of a traditional root NgModule
- Built with standalone components and route-level lazy loading via `loadComponent`
- Angular Router protects `/admin` with `authGuard` and redirects unauthenticated users to `/login`
- `adminDataResolver` preloads customer and analytics data before the admin layout is activated
- `provideHttpClient(withInterceptors(...))` registers a functional JWT interceptor that attaches `Authorization: Bearer <token>`
- Reactive forms power authentication screens with built-in Angular validators
- `AuthService` uses `BehaviorSubject` state plus `localStorage` to persist session information
- `CustomerService` and `AnalyticsService` include lightweight caching so dashboard and list screens can reuse recent data
- Strict TypeScript configuration plus strict Angular template checks improve maintainability
- Tailwind directives are loaded from `src/styles.css` and compiled through PostCSS

### Frontend Structure

- `src/app/core`: shared application logic such as guards, interceptors, typed models, and API services
- `src/app/features/auth`: standalone login and register screens
- `src/app/features/admin`: dashboard, customers, billing, and analytics feature pages
- `src/app/shared`: reusable layout pieces such as the admin layout, navbar, and sidebar
- `src/environments`: environment configuration, including the API gateway base URL

### Frontend Feature Areas

- `login`: email/password authentication form backed by `AuthService`
- `register`: account creation flow that posts through the gateway
- `admin/dashboard`: overview metrics built from customer and analytics data
- `admin/customers`: customer CRUD-oriented screen backed by `CustomerService`
- `admin/billing`: billing account view built from customer-related billing data
- `admin/analytics`: fraud and passed-account visibility sourced from analytics endpoints

### Frontend Service Layer

- `AuthService` manages login, registration, token storage, and user session state
- `CustomerService` handles CRUD operations, normalizes backend DTO fields, and refreshes cached customer data after mutations
- `BillingService` exposes billing-oriented account data to the UI by reusing the customer-facing data flow
- `AnalyticsService` aggregates fraud and passed records, caches analytics responses briefly, and computes dashboard metrics

### Frontend-to-Backend Contract

- Base gateway URL: `http://localhost:4004`
- Protected requests include `Authorization: Bearer <token>`
- Authentication calls go through `/auth/login` and `/auth/auth/register`
- Customer and analytics data are requested through `/api/customers` and `/api/analytics/accounts/*`
- The frontend consumes backend data through a single gateway-facing API layer rather than calling microservices directly

## Communication Patterns

### REST

Used for:

- Frontend to API Gateway communication
- Public authentication and customer APIs
- Analytics query endpoints

### gRPC

Used for:

- `Clients-Service` to `Billing-Service`

Why:

- Strong contract definition with Protocol Buffers
- Lightweight internal communication
- Clear separation between public API concerns and internal service concerns

### Kafka

Used for:

- User registration events
- Customer-related events consumed by analytics

Why:

- Decouples downstream processing from synchronous request handling
- Enables asynchronous fraud analysis and event-driven workflows

## Data and Runtime Topology

The local Docker environment uses:

- A PostgreSQL instance for customer-related persistence
- A dedicated PostgreSQL instance for authentication
- A dedicated PostgreSQL instance for analytics
- Kafka as the event bus
- Docker networks and health checks for service coordination

This setup reflects practical local orchestration rather than a single-process demo application.

## Key Backend Endpoints

Gateway-facing routes currently represented by the codebase include:

- `POST /auth/login`
- `GET /auth/validate`
- `POST /auth/auth/register`
- `GET /api/customers`
- `POST /api/customers/create`
- `PUT /api/customers/update/{id}`
- `DELETE /api/customers/{id}`
- `GET /api/analytics/accounts/fraud`
- `GET /api/analytics/accounts/passed`

Internal service contract:

- `BillingService.CreateBillingAccount(...)` over gRPC

## What This Project Demonstrates

- End-to-end ownership across frontend, backend, integration, and infrastructure
- Secure gateway-based API design
- Separation of concerns across services
- Event-driven processing with Kafka
- Internal RPC design with gRPC and Protocol Buffers
- Real-world frontend architecture with routing, guards, interceptors, and typed service layers
- Containerized local development and multi-service orchestration

In practical terms, this project demonstrates the ability to design and implement distributed application workflows, not just individual screens or isolated APIs.

