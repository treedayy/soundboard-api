# SoundBoard API

A RESTful audio sample management platform built with **Java 21**, **Spring Boot 3.2**, and **Spring Security** with **JWT authentication**. Upload, tag, search, and organize audio samples with rich music metadata (BPM, key, genre, instrument).

## Tech Stack

- **Java 21** + **Spring Boot 3.2**
- **Spring Data JPA** (Hibernate) with H2 (dev) / PostgreSQL (prod)
- **Spring Security** + JWT (jjwt 0.12.5)
- **Bean Validation** (Jakarta)
- **Lombok**
- **Maven**

## Architecture

```
src/main/java/com/soundboard/
├── SoundboardApplication.java      # Entry point
├── config/
│   ├── SecurityConfig.java         # JWT filter chain, CORS, auth rules
│   └── GlobalExceptionHandler.java # Centralized error handling
├── controller/
│   ├── AuthController.java         # POST /register, /login
│   ├── SampleController.java       # Full CRUD + search + file upload/download
│   └── MetadataController.java     # Genre/instrument/key discovery
├── dto/
│   └── Dtos.java                   # Request/response DTOs with validation
├── model/
│   ├── User.java                   # User entity with roles
│   └── Sample.java                 # Audio sample entity with music metadata
├── repository/
│   ├── UserRepository.java
│   └── SampleRepository.java       # Custom JPQL queries for advanced search
├── security/
│   ├── JwtUtil.java                # Token generation/validation
│   └── JwtAuthFilter.java          # OncePerRequestFilter for Bearer tokens
└── service/
    ├── AuthService.java            # Registration + login with BCrypt
    └── SampleService.java          # Business logic, file I/O, ownership checks
```

## Quick Start

```bash
# Clone and run (uses H2 in-memory database by default)
git clone https://github.com/yourusername/soundboard-api.git
cd soundboard-api
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. H2 console available at `/h2-console`.

## API Endpoints

### Auth
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Create account | No |
| POST | `/api/auth/login` | Get JWT token | No |

### Samples
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/samples` | Upload sample (multipart) | Yes |
| GET | `/api/samples` | List all (paginated) | No |
| GET | `/api/samples/{id}` | Get by ID | No |
| GET | `/api/samples/mine` | Get my samples | Yes |
| GET | `/api/samples/user/{username}` | Get user's samples | No |
| GET | `/api/samples/search` | Advanced search | No |
| GET | `/api/samples/tag/{tag}` | Filter by tag | No |
| PUT | `/api/samples/{id}` | Update metadata | Yes (owner) |
| DELETE | `/api/samples/{id}` | Delete sample | Yes (owner) |
| GET | `/api/samples/{id}/download` | Download file | No |

### Metadata
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/metadata/genres` | All genres |
| GET | `/api/metadata/instruments` | All instruments |
| GET | `/api/metadata/keys` | Musical keys |
| GET | `/api/metadata/stats` | Platform stats |

## Usage Examples

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"hriday","email":"h@example.com","password":"securepass123"}'
```

### Upload a Sample
```bash
curl -X POST http://localhost:8080/api/samples \
  -H "Authorization: Bearer <token>" \
  -F 'metadata={"name":"808 Kick","genre":"Hip Hop","bpm":140,"musicalKey":"C","instrument":"Drum","isLoop":false,"tags":["808","kick","trap"]};type=application/json' \
  -F "file=@kick.wav"
```

### Advanced Search
```bash
# Find hip hop drum loops between 120-150 BPM
curl "http://localhost:8080/api/samples/search?genre=Hip%20Hop&instrument=Drum&bpmMin=120&bpmMax=150&isLoop=true&page=0&size=20"
```

## Search Features

The advanced search endpoint supports filtering by:
- **Text query** — matches sample name and description
- **Genre** — exact match (case-insensitive)
- **Instrument** — exact match (case-insensitive)
- **Musical key** — e.g., `C`, `Am`, `F#m`
- **BPM range** — min/max bounds
- **Loop status** — `true`/`false`
- **Tags** — via `/api/samples/tag/{tag}`

All list endpoints support pagination (`page`, `size`, `sort`).

## PostgreSQL Setup (Production)

Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/soundboard
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

## License

MIT
