# Database Design

```mermaid
erDiagram
    ROLES ||--o{ USERS : has
    USERS ||--o{ PROJECTS : manages
    PROJECTS ||--o{ TEAMS : has
    USERS ||--o{ TEAMS : joins
    PROJECTS ||--o{ TASKS : contains
    USERS ||--o{ TASKS : assigned

    ROLES { int id PK
            string name }
    USERS { int id PK
            string name
            string email
            int role_id FK }
    PROJECTS { int id PK
               string name
               int manager_id FK }
    TEAMS { int id PK
            int project_id FK
            int user_id FK }
    TASKS { int id PK
            string title
            string status
            int project_id FK
            int assigned_to FK }
```