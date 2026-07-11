# ae_2026_01_1473_santiago_vallejo_roles

Microservicio de estacionamiento con **autorización por roles** (AWS Cognito).

Partiendo del repo base del curso, se agregó:

- User Pool **propio** de Cognito (grupos `ADMIN` y `USER`)
- `SecurityConfig` con `JwtAuthenticationConverter` (`cognito:groups` → `ROLE_*`)
- Solo **ADMIN** crea espacios; solo **USER** registra entrada/salida

## Stack

- Kotlin + Spring Boot 4 + Gradle Kotlin DSL + Java 21
- PostgreSQL (`docker-compose.yml`, puerto host **5433**)
- Paquete: `com.pucetec.roles`
- App: `http://localhost:8787`

## Endpoints

| Método | Ruta | Acceso |
|--------|------|--------|
| GET | `/parking-spaces/available` | Público |
| POST | `/parking-spaces` | ADMIN |
| POST | `/tickets/entry` | USER |
| POST | `/tickets/exit` | USER |

## Cómo correr

```bash
docker compose up -d
# Configura issuer-uri de TU User Pool en src/main/resources/application.yaml
./gradlew bootRun
./gradlew test
```

Guía Cognito: ver `COGNITO_PASOS.md` y `homework_roles.md`.  
Evidencias: carpeta `evidence/`.
