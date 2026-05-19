# CopMap Backend: Police Operation Tracking System

**Developer:** Avinash Kumar  
**Email:** avinash797976@gmail.com  
**Phone:** 7979761327  

## Project Overview
This project is a dedicated backend solution for CopMap, built to manage real-world law enforcement operations. The core objective is to digitally orchestrate various police tasks, such as active Patrolling, static Bandobast, and Nakabandi checkpoints. 

The application governs the entire workflow—from the initial planning stages by station commanders to the assignment of officers, live GPS coordinate tracking, and the generation of final PDF reports upon completion.

## Architectural Approach
This backend was developed as a **Modular Monolithic Application** utilizing **Java 21** and **Spring Boot 3**. 
- **Data Persistence:** Managed via PostgreSQL using a JPA inheritance strategy to handle the specific attributes of different operation subtypes (Patrol, Bandobast, Nakabandi) under a single unified schema.
- **High-Speed Caching:** Redis is implemented to cache active operation metadata and process high-frequency location pings without overwhelming the primary database.
- **Live Broadcasting:** STOMP-based WebSockets are configured to push real-time coordinate updates to client dashboards.
- **Authentication & Authorization:** Secured using stateless JSON Web Tokens (JWT) combined with a strict Role-Based Access Control (RBAC) model.
- **Internal Event Mechanism:** Spring Application Events are heavily utilized to decouple the ingestion of location data from secondary processes like database persistence and WebSocket broadcasting.

## Engineering Decisions & Trade-offs
* **Monolith over Microservices:** Given the tightly coupled nature of police operations and assignments, a modular monolith was selected. It avoids the latency and complexity of distributed transactions while maintaining clean domain boundaries internally.
* **WebSockets vs SSE:** WebSockets were chosen over Server-Sent Events to allow for potential future requirements where clients (officers) might need to send continuous two-way streams of data to the server.
* **Async Location Processing:** Directly writing continuous GPS pings to PostgreSQL would cause massive I/O bottlenecks. Therefore, location data is first captured via REST, immediately updated in Redis, and an asynchronous event is fired to handle the actual database insertion.

## Key Features Implemented
- Complete JWT-based security with roles for Officers, Station Officers, and Supervisors.
- Polymorphic data models for operations.
- Shift assignment engine with overlapping schedule validation.
- Real-time location tracking pipeline (REST -> Redis -> WebSocket -> Async DB).
- Cross-cutting concerns handled via Aspect-Oriented Programming (AOP) for immutable audit logs.
- Automated PDF report generation using OpenPDF.
- Containerized infrastructure (PostgreSQL, Redis) orchestrated via Docker Compose.
- Comprehensive Postman collection provided for API testing.

## Local Setup & Execution

1. **Spin up the Database and Cache:**
```bash
docker-compose up -d
```

2. **Compile the Project:**
```bash
./gradlew clean build -x test
```

3. **Start the Spring Boot Server:**
```bash
./gradlew bootRun
```
*Note: The server is configured to run on port `8082` to avoid common port conflicts.*
