# CopMap Architecture Diagrams

## 1. System Architecture

```mermaid
graph TD
    Client[Mobile App / Web Dashboard]
    
    subgraph "Spring Boot Backend (Modular Monolith)"
        Controller[REST Controllers & WebSocket Endpoints]
        Service[Business Logic Layer]
        EventBus[Spring Application Events]
        Repository[Data Access Layer]
        
        Controller --> Service
        Service --> EventBus
        EventBus --> Service
        Service --> Repository
    end
    
    subgraph "Infrastructure Layer"
        Redis[(Redis Cache / PubSub)]
        PostgreSQL[(PostgreSQL Database)]
    end
    
    Client -- "REST / HTTP" --> Controller
    Client -- "WebSocket (STOMP)" --> Controller
    
    Service -- "Write/Read" --> PostgreSQL
    Service -- "Cache/Retrieve Location" --> Redis
    
    EventBus -. "Async Write" .-> PostgreSQL
    EventBus -. "Broadcast" .-> Redis
```

## 2. Database Schema (Subtype Modeling)

```mermaid
erDiagram
    users {
        bigint id PK
        varchar username
        varchar password
        varchar role "ROLE_OFFICER, ROLE_STATION_OFFICER, ROLE_SUPERVISOR"
        varchar badge_number
    }

    operations {
        bigint id PK
        varchar type "PATROL, BANDOBAST, NAKABANDI"
        varchar status
        timestamp start_time
        timestamp end_time
    }

    patrol_details {
        bigint operation_id FK
        varchar route_path
        varchar vehicle_number
    }

    bandobast_details {
        bigint operation_id FK
        varchar event_name
        int expected_crowd
    }

    nakabandi_details {
        bigint operation_id FK
        varchar checkpoint_location
        varchar target_vehicles
    }

    assignments {
        bigint id PK
        bigint operation_id FK
        bigint user_id FK
        varchar status
        timestamp shift_start
        timestamp shift_end
    }

    location_logs {
        bigint id PK
        bigint assignment_id FK
        float latitude
        float longitude
        timestamp timestamp
    }

    audit_logs {
        bigint id PK
        bigint user_id FK
        varchar action
        varchar details
        timestamp timestamp
    }

    users ||--o{ assignments : "has"
    operations ||--o{ assignments : "includes"
    operations ||--|| patrol_details : "is subtype"
    operations ||--|| bandobast_details : "is subtype"
    operations ||--|| nakabandi_details : "is subtype"
    assignments ||--o{ location_logs : "tracks"
    users ||--o{ audit_logs : "performs"
```

## 3. Real-Time Location Tracking Flow

```mermaid
sequenceDiagram
    participant Officer as Mobile App (Officer)
    participant REST as Tracking Controller
    participant Service as Tracking Service
    participant Events as Spring EventBus
    participant Redis as Redis Cache
    participant DB as PostgreSQL
    participant Dashboard as Web Dashboard

    Officer->>REST: POST /api/tracking/location
    REST->>Service: handleLocationUpdate(lat, lng)
    Service->>Redis: Update latest location key
    Service->>Events: publish(LocationReceivedEvent)
    REST-->>Officer: 200 OK (Acknowledge)
    
    Note over Events: Asynchronous Processing
    
    Events->>Service: LocationEventListener
    Service->>DB: Persist to location_logs
    Service->>Dashboard: Broadcast via WebSocket (/topic/operations/{id})
```
