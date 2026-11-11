# سامانه مدیریت درس و تکلیف

Starter project for the Sharif Software Engineering Lab: course and assignment
management with a Persian right-to-left frontend, a Spring Boot API, and an
embedded H2 database.

## Stack

| Component | Version |
| --- | --- |
| Java | 17 |
| Spring Boot | 4.1.2 |
| Maven | 3.9.16 via Maven Wrapper |
| JUnit | 6.1.3 (BOM) |
| Cucumber | 8.0.4 (BDD profile only) |
| H2 | Boot-managed, embedded |
| Frontend | plain HTML/CSS/JavaScript, no build step |

## Run the baseline (simple local mode)

Prerequisites: JDK 17 on `PATH`. Maven, Node, npm, Docker, and an external
database are not required.

Windows PowerShell, from `backend/`:

```
.\mvnw.cmd spring-boot:run
```

macOS / Linux, from `backend/`:

```
./mvnw spring-boot:run
```

Open `http://localhost:8080`. The same application is also available as a
packaged JAR:

```
# Windows PowerShell
.\mvnw.cmd clean package
java -jar target\selab-0.1.0.jar

# macOS / Linux
./mvnw clean package
java -jar target/selab-0.1.0.jar
```

Spring Boot serves the API and the frontend from the same origin. The frontend
source lives in `frontend/` and is copied into `static/` inside the JAR during
the Maven build; there is no second copy of the UI.

### Convenience launch scripts

Optional wrappers are provided in `scripts/`. They build the JAR if it is
missing and use `SERVER_PORT` (default `8080`).

```
# Windows
scripts\start.bat
scripts\stop.bat

# macOS / Linux (make them executable once)
chmod +x scripts/start.sh scripts/stop.sh
scripts/start.sh
scripts/stop.sh
```

## Configuration

### Maven settings

`backend/.mvn/maven.config` points Maven at `backend/.mvn/settings.xml`. That
project-local settings file deliberately does not inherit machine-wide mirrors,
because some internal mirrors do not proxy recent Spring Boot, JUnit, and
Cucumber artifacts. Both the Maven Wrapper and IntelliJ's bundled Maven honor
it (IntelliJ reloads the project after the file is present).

If your organization requires a private mirror, delete
`backend/.mvn/maven.config` and configure `backend/.mvn/settings.xml` (or the
IDE) to use that mirror. The mirror must proxy Maven Central. After changing
settings, run `mvn -U clean` once to refresh cached resolution failures.

| Variable | Default | Purpose |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | HTTP port |
| `SPRING_DATASOURCE_URL` | `jdbc:h2:mem:selab;DB_CLOSE_DELAY=-1;MODE=PostgreSQL` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `sa` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | empty | Database password |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Schema generation |

The PostgreSQL driver is on the runtime classpath, so a separate database can
be selected through these variables. The baseline itself always starts with the
embedded H2 database and needs no external service.

## Demo users

Use the selector in the header to switch between demo students and instructors.
There is no real authentication. The selected user is sent as the
`X-Demo-User-Id` header.

## Tests

Baseline smoke and regression tests:

```
# Windows PowerShell
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

Pedagogical suites, one profile at a time:

```
# Windows PowerShell
.\mvnw.cmd -Ptdd test
.\mvnw.cmd -Pcoverage test
.\mvnw.cmd -Pbdd test

# macOS / Linux
./mvnw -Ptdd test
./mvnw -Pcoverage test
./mvnw -Pbdd test
```

Each profile adds its own test source directory and restricts Surefire to that
package, so a profile runs only its own suite. The suites are independent and
each is completed by exactly one experiment:

| Suite | Location | Experiment |
| --- | --- | --- |
| `tdd` | `src/test/experiments/tdd` | TDD |
| `coverage` | `src/test/experiments/coverage` | JaCoCo and mutation testing |
| `bdd` | `src/test/experiments/bdd` | BDD |

## Experiments

Every experiment starts from the same baseline tag and is developed on its own
branch. Do not merge one experiment branch into another, and do not carry
changes from an earlier experiment into a new one.

The deliberate refactoring and design-pattern teaching areas are limited to:

- `service/SubmissionService.java`
- `service/AnnouncementService.java`
- `service/AssignmentService.java`
- `service/GradeScale.java`

Behavior for those areas is protected by the regression tests under
`src/test/java/ir/ac/sharif/selab/regression/`. Keep those tests unchanged and
green.

Separated infrastructure (Docker, Nginx, PostgreSQL, Compose) is **not** part of
this baseline. The Docker experiment creates those files; the base application
runs without Docker or Kubernetes.

## Layout

```
frontend/                  canonical site assets (HTML/CSS/JS only)
backend/                   Maven project, API, and tests
backend/src/main/resources/application.yml
scripts/                   optional start/stop wrappers (bat and sh)
docs/labs/                 student-facing experiment scopes
```
