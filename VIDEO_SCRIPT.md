# CopMap Backend - Video Explanation Script

**Target Length:** 5 - 8 minutes
**Preparation:** 
- Have your `ARCHITECTURE_DIAGRAMS.md` open.
- Have your database schema (or your IDE with the entity files) open.
- Have Postman open with the `copmap-postman-collection.json` loaded.
- Have your IDE open to show the tracking service and event listeners.

---

## 1. Introduction & Problem Understanding (0:00 - 1:30)

**[Visual: Face Camera or IDE Welcome Screen]**
"Hi, my name is [Your Name], and this is my submission for the CopMap Backend Engineer screening task. Today I'll be walking you through my backend implementation."

"First, I want to touch on how I understood the problem. The core requirement was to support two main police workflows: Patrolling and Bandobast/Nakabandi. Through my research, I realized these are fundamentally different operations."

"Patrolling is highly dynamic—it involves a moving route where an officer covers a beat over a shift. On the other hand, Bandobast and Nakabandi are stationary. A Bandobast involves crowd control at a specific event, while a Nakabandi is a fixed checkpoint for vehicle checks."

"Because of these differences, treating them as just a simple 'type' enum on a generic operation table wouldn't be operationally realistic. So, my design reflects these distinct domain realities."

---

## 2. Architecture & Trade-offs (1:30 - 3:00)

**[Visual: Switch to `ARCHITECTURE_DIAGRAMS.md` - System Architecture]**
"For the architecture, I chose to build a Modular Monolith using Java 21 and Spring Boot, backed by PostgreSQL and Redis."

"A major trade-off I considered was whether to use microservices. I decided against it. For this scope, microservices would introduce unnecessary network latency and deployment complexity. A well-structured modular monolith keeps the domain boundaries clean while remaining highly performant and easier to maintain."

"For real-time features, I chose WebSockets with STOMP over simple polling or Server-Sent Events. WebSockets provide bi-directional, low-latency communication, which is critical for live location tracking and dispatching instant alerts to the dashboard."

---

## 3. Data Modeling (3:00 - 4:30)

**[Visual: Switch to Database Schema Diagram or IDE showing `Operation.java`]**
"Moving on to data modeling, I used JPA Inheritance to accurately model the operations. I have a base `operations` table that holds shared metadata like status, start times, and endpoints."

"Then, I used joined subclass tables: `patrol_details` stores route paths and vehicle numbers, `bandobast_details` tracks the event name and expected crowd, and `nakabandi_details` tracks the checkpoint location."

"This subtype modeling is crucial because it allows the backend to strictly validate the specific requirements of each operation type without bloating a single table with null columns."

"I also built out a robust `assignments` table that tracks exact shift starts and ends, ensuring officers cannot be assigned to overlapping active shifts or join operations they aren't assigned to."

---

## 4. The Real-Time Tracking Flow (4:30 - 6:30)

**[Visual: Switch to IDE showing `TrackingService.java` and `LocationEventListener.java`]**
"The most critical part of the system is the live tracking pipeline. If hundreds of officers are pinging their location every 5 seconds, writing directly to Postgres would cause massive locking issues."

"To solve this, I designed an event-driven ingestion flow. When a location ping hits the Tracking Controller, it first updates the latest coordinates in Redis. This gives the dashboard blazing-fast read access to the current location."

"Then, instead of blocking the HTTP thread, the service publishes a Spring Application Event (`LocationReceivedEvent`). An asynchronous listener picks up this event, broadcasts the payload to the specific WebSocket topic for that operation, and persists the historical log to PostgreSQL for the audit trail."

"This isolates the high-throughput write path from the broadcasting path, making the system highly resilient and scalable."

---

## 5. Security & Auditing (6:30 - 7:30)

**[Visual: Show `SecurityConfig.java` and `AuditAspect.java`]**
"On the security front, I implemented stateless JWT authentication. The system enforces strict Role-Based Access Control. For example, a standard `ROLE_OFFICER` can only ping locations, while a `ROLE_STATION_OFFICER` can create operations and assign personnel."

"I also built an append-only audit trail using Spring AOP (Aspect-Oriented Programming). By just tagging critical service methods with a custom `@Auditable` annotation, the system automatically logs who performed what action without cluttering the business logic."

"Finally, when an operation is closed, the system can generate a PDF report summarizing the assignments and execution."

---

## 6. Demonstration & Conclusion (7:30 - 9:00)

**[Visual: Open Postman]**
"I have provided a full Postman collection. Using Docker Compose, you can easily spin up the Postgres and Redis instances. As you can see here, if I hit the login endpoint, I get my JWT token."

*(Briefly trigger a location ping in Postman and show a successful 200 OK response)*

"Overall, this architecture focuses heavily on operational realism, decoupled data flows, and robust backend constraints. Thank you for your time, and I'd be happy to discuss the codebase further in an interview."
