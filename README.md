# SocialSpher
A backend application built using Java, Spring Boot, Spring Data JPA, and PostgreSQL. The project follows a layered architecture to provide a maintainable and scalable REST API backend.

### Primary Engineering Capabilities

**1. Personalized Feed**

- Retrieves posts from followed users.
- Applies relevance-based ranking.
- Supports pagination.
- Uses Redis caching to improve read performance.
- Uses PostgreSQL as the primary data source.

**2. Event-Driven Notification System**

- Processes like, comment, and follow events asynchronously using Apache Kafka.
- Persists notification history in PostgreSQL.
- Uses WebSocket for real-time notification delivery.
- Implements the Transactional Outbox Pattern for reliable event publishing.
- Supports idempotent event consumption.

---

## Key Features

### Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- BCrypt password hashing.
- Secure endpoint authorization.
- Input validation.

### User Management
- View and update user profiles.
- Follow and unfollow users.
- View followers and following lists.
- Prevent duplicate follow relationships.
- Prevent users from following themselves.

### Post Management
- Create image-based posts.
- Add captions and image references.
- Retrieve posts.
- Delete own posts.
- Store image references using Cloudinary or AWS S3.

### Engagement
- Like and unlike posts.
- Add comments.
- Retrieve comments with pagination.
- Prevent duplicate likes.

### Personalized Feed
- Display posts from followed accounts.
- Apply relevance-based ranking.
- Support stable pagination.
- Redis cache-aside implementation.

### Notifications
- Like notifications.
- Comment notifications.
- Follow notifications.
- Notification history.
- Unread notification count.
- Mark notifications as read.
- Real-time notification delivery through WebSocket.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React.js |
| Backend | Java 17 |
| Framework | Spring Boot 3.x |
| Security | Spring Security, JWT, BCrypt |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Database | PostgreSQL |
| Messaging | Apache Kafka |
| Caching | Redis |
| Real-time Communication | Spring WebSocket |
| Testing | JUnit 5, Mockito |
| API Documentation | Springdoc OpenAPI / Swagger |
| Code Quality | SonarQube |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| Image Storage | Cloudinary / AWS S3 |
| Version Control | Git, GitHub |

---
## Database Design

PostgreSQL is used as the primary relational database because the application has well-defined relationships and requires transactional consistency.

### Main Database Tables

| Table | Responsibility |
|---|---|
| users | User account information |
| follows | Follower and following relationships |
| posts | Post information |
| post_media | Image references and metadata |
| likes | Post likes |
| comments | Post comments |
| notifications | Notification history |
| outbox_events | Pending and published events |
| processed_events | Consumer idempotency tracking |

### Database Constraints and Indexing

- Unique constraint on normalized email.
- Unique constraint on username.
- Unique constraint on follower and following pairs.
- Unique constraint on user and post likes.
- Foreign key relationships.
- Indexes for feed retrieval and notification history.
- Transaction management for consistent database operations.

---

## Security

Security is implemented using Spring Security and JWT.

Key security practices:

- JWT-based stateless authentication.
- BCrypt password hashing.
- Authentication and authorization checks.
- Ownership validation for posts and profiles.
- Input validation.
- Secure handling of application secrets.
- Environment-based configuration.

---

## Project Structure

```text
connect-backend/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/socialsphere/
│   │   │       ├── auth/
│   │   │       ├── user/
│   │   │       ├── post/
│   │   │       ├── feed/
│   │   │       ├── notification/
│   │   │       └── config/
│   │   │
│   │   └── resources/
│   │       └── application.yml
│   │
│   └── test/
│       └── java/
│
├── .mvn/
├── Dockerfile
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml
├── .gitignore
└── README.md
```
```

## Prerequisites

Install the following before running the application:

- Java 17 or higher.
- Maven.
- Docker Desktop.
- Git.
- PostgreSQL (if running outside Docker).
- Redis.
- Apache Kafka.

## Database Configuration

The application uses PostgreSQL as its relational database.

Configure the database in `application-dev.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5434/connect_db
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:root}

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

For production, use environment variables or a secrets manager for database credentials.

## Getting Started

### 1. Clone the Repository

```bash
git clone <https://github.com/javadev462/SocialSphere>
```

### 2. Navigate to Project

```bash
cd connect-backend
```
### 3. Configure Application Properties

Configure PostgreSQL, Kafka, Redis, JWT and image storage settings in `application.yml`.

Use environment variables for sensitive credentials.

### 4. Start Docker Containers

```bash
docker compose up -d
```
Ensure PostgreSQL, Redis and Kafka are running before starting the application.

### 4. Build the Application

Windows:

```bash
mvnw.cmd clean install
```

Linux / macOS:

```bash
./mvnw clean install
```

### 5. Run the Application

```bash
mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```
The application will start on the configured Spring Boot server port.

## Docker Commands

Start containers:

```bash
docker compose up -d
```

Check running containers:

```bash
docker compose ps
```

Stop containers:

```bash
docker compose down
```

View logs:

```bash
docker compose logs -f
```

## API Documentation

The project uses Springdoc OpenAPI for API documentation.

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

The exact URL depends on the configured application port and context path.

---

## Testing

JUnit 5 and Mockito are used for unit and integration testing.

### Important Test Scenarios

- Reject duplicate email and username registrations.
- Verify BCrypt password hashing.
- Prevent unauthorized profile updates.
- Prevent deletion of another user's posts.
- Prevent self-follow and duplicate follow operations.
- Prevent duplicate likes.
- Verify feed pagination and ranking.
- Verify outbox retry when Kafka is unavailable.
- Verify duplicate Kafka events do not create duplicate notifications.
- Verify offline users can retrieve persisted notifications.
- Verify Redis failure does not break database-backed feed retrieval.

### Run Tests

```bash
mvnw.cmd test
```

---

## Code Quality

SonarQube is used for static code analysis and code quality monitoring.

Run analysis using:

```bash
mvn clean verify sonar:sonar
```

Configure the SonarQube server URL and authentication token through environment variables or Maven configuration.

---
## Future Enhancements

The following features are outside the scope of the initial release:

- Direct messaging.
- Stories and reels.
- Live streaming.
- Video processing and transcoding.
- Machine-learning-based recommendations.
- Advanced content moderation.
- Advertisement management.
- Advanced analytics.
- Distributed deployment and multi-region support.

---

## Author

**Ronak Rathore**

Java Backend Developer

---

## License

This project is intended for learning, development, and demonstration purposes.
