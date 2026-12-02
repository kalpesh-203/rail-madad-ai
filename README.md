# Rail Madad AI — Version 2


This is a runnable Java/Spring Boot + PostgreSQL complaint-management application with a React frontend and a swappable AI orchestration layer.
### Scope

Included:
- Passenger registration/login
- JWT authentication
- PASSENGER / OFFICER / ADMIN roles
- Complaint registration and tracking
- PostgreSQL
- Categories/subcategories/departments
- Status history
- Feedback schema
- Attachments schema
- AI analysis table with pgvector
- Rule-based Hindi/English classification
- Regex entity extraction
- Sentiment + safety override
- pgvector cosine-similarity duplicate detection
- Officer dashboard + AI panel
- Docker Compose with PostgreSQL + pgvector

## Important AI note
The classification, sentiment and embedding implementations are deliberately swappable baseline services.

`EmbeddingService` uses a deterministic SHA-256-derived 32-dimensional vector so the project can demonstrate the pgvector flow without an external AI API. It is NOT a semantic production embedding model.

Likewise, replace `RuleBasedClassificationService` with a provider/model-backed `ClassificationService`.

The AI output is decision support. Officers remain responsible for final action.

Docker (recommended, easiest pgvector setup)

Requirements:
- Docker Desktop
- Java 21 + Maven only if you want to build the backend locally; Docker can build it too
- Node is not required when using Docker


Open:
- Frontend: http://localhost
- Backend: http://localhost:8080

The database uses `pgvector/pgvector:pg16`, so pgvector is already included. Flyway also runs:


Admin:
- email: admin@railmadad.local
- password: admin123

Officer:
- email: officer@railmadad.local
- password: officer123

Change these for any non-demo deployment.

## AI pipeline

Complaint
-> language detection
-> category/subcategory baseline
-> entity extraction
-> sentiment + safety override
-> weighted priority score
-> embedding
-> pgvector related-case search
-> AI analysis record
-> officer review

### Priority formula

`Priority Score = 0.3 Safety + 0.2 Urgency + 0.2 Impact + 0.3 Recurrence`

Thresholds in this demo:
- >= 0.80 CRITICAL
- >= 0.60 HIGH
- >= 0.35 MEDIUM
- otherwise LOW

The thresholds and weights should be validated against labelled research data before claiming production accuracy.

## API overview

Auth:
- POST `/api/auth/register`
- POST `/api/auth/login`

Reference:
- GET `/api/reference/categories`
- GET `/api/reference/categories/{id}/subcategories`
- GET `/api/reference/departments`

Passenger:
- POST `/api/complaints`
- GET `/api/complaints/track/{complaintNumber}`

Officer/Admin:
- GET `/api/officer/complaints`
- POST `/api/officer/complaints/{number}/status?value=IN_PROGRESS`
- POST `/api/ai/analyze/{complaintId}`
- GET `/api/ai/analysis/{complaintId}`

Admin:
- GET `/api/admin/users`

## Project structure

```text
rail-madad-ai-v2/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── README.md
├── src/main/java/com/railmadad/
│   ├── ai/
│   ├── config/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   ├── security/
│   └── service/
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/
│       ├── V1__users_roles_departments.sql
│       ├── V2__categories_subcategories.sql
│       ├── V3__complaints_attachments_history_feedback.sql
│       └── V4__ai_analysis_pgvector_routing.sql
└── frontend/
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    └── src/
        ├── main.jsx
        └── style.css
```



## Research alignment

The architecture follows the supplied research report's pipeline: language detection, category/intent classification, entity extraction, sentiment/urgency, similar-complaint retrieval, priority prediction, authority recommendation, human review, action/escalation and feedback/analytics.

The report specifically emphasizes AI as decision support rather than replacement of human decision-making.
