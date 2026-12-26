# Entity diagram

```mermaid
erDiagram
    CATEGORY ||--o{ COURSE : contains
    COURSE }o--o{ COURSE : requires
    COURSE ||--o{ ENROLLMENT : has
    LEARNER ||--o{ ENROLLMENT : makes
    CATEGORY { long id PK
        string name UK }
    COURSE { long id PK
        string title
        string description
        enum level
        long category_id FK }
    LEARNER { long id PK
        string firstName
        string lastName
        string email UK }
    ENROLLMENT { long id PK
        long learner_id FK
        long course_id FK
        int progress
        instant enrolledAt }
```
