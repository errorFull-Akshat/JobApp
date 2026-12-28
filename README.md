# JobApp

A job listings REST API built with Spring Boot, secured with Spring Security, JWT and Google login.

**Stack:** Java 21, Spring Boot 3.2, Spring Security, Spring Data JPA, Hibernate, PostgreSQL, Spring AOP, Docker, Maven

## Features

- Create, read, update and delete job posts
- Case-insensitive keyword search across job title and description
- Register and log in with a username and password, stored as BCrypt hashes
- Google OAuth2 login that returns the same kind of JWT as normal login
- Stateless security: every request outside `/auth` and the login flow needs a valid token
- AOP aspects for logging, execution time and input correction, kept out of the service code

## How login works

1. `POST /auth/register` creates a user.
2. `POST /auth/login` checks the password and returns a JWT that is valid for one hour.
3. Send the token on every other request as `Authorization: Bearer <token>`.
4. `JwtFilter` verifies the signature and expiry, then loads the user.

## API

| Method | Endpoint | Token | Description |
|---|---|:---:|---|
| `POST` | `/auth/register` | No | Create an account |
| `POST` | `/auth/login` | No | Get a JWT |
| `GET` | `/oauth2/authorization/google` | No | Log in with Google and get a JWT |
| `GET` | `/jobPosts` | Yes | List all jobs |
| `GET` | `/jobPost/{postId}` | Yes | Get one job |
| `GET` | `/jobPosts/keyword/{keyword}` | Yes | Search jobs |
| `POST` | `/jobPost` | Yes | Add a job |
| `PUT` | `/jobPost` | Yes | Update a job |
| `DELETE` | `/jobPost/{postId}` | Yes | Delete a job |
| `GET` | `/load` | Yes | Add five sample jobs |

Register or log in:

```json
{
  "username": "akshat",
  "password": "choose-a-password"
}
```

Add a job:

```json
{
  "postId": 6,
  "postProfile": "Backend Developer",
  "postDesc": "Build and maintain REST APIs with Spring Boot",
  "reqExperience": 1,
  "postTechStack": ["Java", "Spring Boot", "PostgreSQL"]
}
```

## Run it locally

You need Java 21, Maven and PostgreSQL.

1. Create a database called `jobapp`.
2. Create `src/main/resources/application-local.properties`. Git ignores this file.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/jobapp
spring.datasource.username=postgres
spring.datasource.password=your-password
```

3. Start the app with `mvn spring-boot:run`. It runs on `http://localhost:8080`.

## Configuration

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL of the PostgreSQL database |
| `DB_USERNAME`, `DB_PASSWORD` | Database login |
| `JWT_SECRET` | Base64 signing key, at least 32 bytes. Always set your own outside local development |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Needed only for Google login |

## Run it with Docker

The image packages the built jar, so build that first.

```bash
mvn clean package -DskipTests
docker build -t jobapp .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/jobapp \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=your-password \
  -e JWT_SECRET=your-base64-secret \
  jobapp
```

The app has also been deployed as a container on AWS using EC2 and ECS.

## Tests

```bash
mvn test "-Dtest=JobServiceTest,JwtServiceTest"
```

These cover token expiry, tampering and wrong signing keys, keyword search, and the AOP rule that corrects negative IDs. They don't need a database.
