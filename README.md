# CopMap Backend - Police Operations Management

## Problem Understanding
CopMap is a backend system designed to support real-world police workflows, specifically focusing on **Patrolling** and **Bandobast/Nakabandi** operations. 
* **Patrolling** involves dynamic, moving routes where officers monitor assigned beats.
* **Bandobast & Nakabandi** are stationary operations involving crowd deployment, event management, or fixed checkpoints.

The system requires handling the end-to-end lifecycle of these operations: planning by station officers, assigning on-duty officers, monitoring live locations, and closing operations with an immutable audit trail.

## Architecture
The system is built as a **Modular Monolith** using **Spring Boot (Java 21)**. 
- **Database (PostgreSQL):** Relational data mapping with JPA Inheritance (Base `operations` table with `patrol_details`, `bandobast_details`, and `nakabandi_details` sub-tables).
- **Caching (Redis):** Fast access to active operation data and latest tracked coordinates.
- **Real-Time Updates (WebSockets + STOMP):** Live location broadcasting to dashboards segmented by specific topics.
- **Security:** Stateless JWT authentication with Role-based Access Control (RBAC).
- **Event-Driven Internals:** Spring Application Events decouple location ingestion from WebSocket broadcasting and auditing.

## Trade-offs
* **Modular Monolith vs. Microservices:** Opted for a modular monolith over microservices. A microservice architecture would overcomplicate the deployment and increase latency for this scope. The monolithic approach keeps domain boundaries clean while simplifying the operational overhead.
* **WebSocket Broadcasting vs. SSE:** Chose WebSockets (with STOMP) over Server-Sent Events (SSE) because it provides bi-directional communication, making it easier to scale or add client-to-server messaging in the future.
* **Polling vs Redis Pub/Sub for Tracking:** Storing high-frequency location data directly in PostgreSQL would cause locking and performance issues. Instead, location pings update Redis first and fire async events to batch/persist to the database.

## What Was Implemented vs. Skipped
**Implemented:**
* Full JWT Authentication & Role-Based Access (Station Officer, Supervisor, Patrol Officer).
* Subtype Entity Data Modeling for Operations (Patrol, Bandobast, Nakabandi).
* Assignment logic checking for active/overlapping shifts.
* Real-time location ingestion, Redis caching, and WebSocket broadcasting.
* AOP-based Audit Logging for tracking critical system actions.
* PDF Generation for closed operations.
* Docker Compose setup for infrastructure (PostgreSQL & Redis).
* Postman Collection for easy API testing.

**Skipped / Future Enhancements:**
* Notification Channels (Email/FCM): Skipped in favor of real-time WebSocket dashboard alerts.
* Automated Test Cases: Focused strictly on core domain logic and robust architecture within the limited timeframe.
* Frontend integration: Only the backend APIs are provided.

## Docker Run Instructions

1. **Start the Infrastructure (PostgreSQL & Redis):**
```bash
docker-compose up -d
```

2. **Build the Application:**
```bash
./gradlew clean build -x test
```

3. **Run the Application Locally:**
```bash
java -jar build/libs/copmap-backend-0.0.1-SNAPSHOT.jar
```

Alternatively, you can run it via Gradle:
```bash
./gradlew bootRun
```
The server will start on `http://localhost:8080`.
