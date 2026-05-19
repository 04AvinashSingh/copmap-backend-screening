# CopMap System Architecture

## 1. High-Level Component Design

```mermaid
graph TD
    ClientApp[Mobile / Web Client]
    
    subgraph "Backend Core (Spring Boot)"
        API[API & WebSocket Controllers]
        BizLogic[Core Business Services]
        EventDispatcher[Internal Event Publisher]
        DBAccess[JPA Repositories]
        
        API --> BizLogic
        BizLogic --> EventDispatcher
        EventDispatcher --> BizLogic
        BizLogic --> DBAccess
    end
    
    subgraph "Infrastructure"
        RedisCache[(Redis Data Store)]
        PostgresDB[(PostgreSQL)]
    end
    
    ClientApp -- "HTTP REST" --> API
    ClientApp -- "STOMP WebSocket" --> API
    
    BizLogic -- "CRUD Operations" --> PostgresDB
    BizLogic -- "Read/Write State" --> RedisCache
    
    EventDispatcher -. "Async Logging" .-> PostgresDB
    EventDispatcher -. "Live Broadcast" .-> RedisCache
```

## 2. Relational Entity Schema

```mermaid
erDiagram
    sys_users {
        bigint id PK
        varchar badge_number
        varchar full_name
        varchar encrypted_password
        varchar user_role "OFFICER, STATION_OFFICER, SUPERVISOR"
    }

    police_operations {
        bigint id PK
        varchar op_type "PATROL, BANDOBAST, NAKABANDI"
        varchar current_status
        timestamp start_datetime
        timestamp end_datetime
    }

    patrol_data {
        bigint operation_id FK
        varchar route_details
        varchar vehicle_info
    }

    bandobast_data {
        bigint operation_id FK
        varchar event_description
        int estimated_attendees
    }

    nakabandi_data {
        bigint operation_id FK
        varchar checkpoint_zone
        varchar target_vehicle_type
    }

    shift_assignments {
        bigint id PK
        bigint operation_id FK
        bigint user_id FK
        varchar shift_status
        timestamp start_time
        timestamp end_time
    }

    gps_logs {
        bigint id PK
        bigint assignment_id FK
        float lat
        float lng
        timestamp recorded_at
    }

    system_audit_logs {
        bigint id PK
        bigint user_id FK
        varchar performed_action
        varchar record_details
        timestamp executed_at
    }

    sys_users ||--o{ shift_assignments : "receives"
    police_operations ||--o{ shift_assignments : "has"
    police_operations ||--|| patrol_data : "extends as"
    police_operations ||--|| bandobast_data : "extends as"
    police_operations ||--|| nakabandi_data : "extends as"
    shift_assignments ||--o{ gps_logs : "generates"
    sys_users ||--o{ system_audit_logs : "creates"
```

## 3. Real-Time Tracking Data Flow

```mermaid
sequenceDiagram
    participant MobileDevice as Officer's Mobile
    participant RestEndpoint as Location Controller
    participant TrackingSvc as Location Service
    participant AsyncEvents as ApplicationEventPublisher
    participant RedisStore as Redis Cache
    participant RDBMS as Postgres DB
    participant ControlRoom as Web Dashboard

    MobileDevice->>RestEndpoint: POST /api/tracking/location
    RestEndpoint->>TrackingSvc: processCoordinate(lat, lng)
    TrackingSvc->>RedisStore: cacheLatestLocation()
    TrackingSvc->>AsyncEvents: fire(LocationReceivedEvent)
    RestEndpoint-->>MobileDevice: 200 OK (Received)
    
    Note over AsyncEvents: Processed asynchronously to avoid blocking
    
    AsyncEvents->>TrackingSvc: onLocationReceived()
    TrackingSvc->>RDBMS: save(LocationLog)
    TrackingSvc->>ControlRoom: push via WebSocket (/topic/operations/{id})
```
