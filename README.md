# Backend Engineering with Claude — Course Resources

Companion code and prompts for the Udemy course
**Backend Engineering with Claude: Beyond Vibe Coding**.

**Stack:** Java 21 · Spring Boot 3 · PostgreSQL · Flyway · Spring Security · Testcontainers

## What's in here

### Code snapshots

The course builds a single **Orders API** project, section by section. Each
folder is a snapshot of the project at the end of that section:

| Folder | Section |
|---|---|
| [`section-02/`](section-02/) | API Design |
| [`section-03/`](section-03/) | Databases, JPA & Migrations |
| [`section-04/`](section-04/) | Auth & Security |
| [`section-05/`](section-05/) | Testing |
| [`section-06/`](section-06/) | Background Jobs |
| [`section-07/`](section-07/) | Observability |
| [`section-08-final/`](section-08-final/) | Capstone (final project) |

Each snapshot is a standalone Maven project — open the folder and run it on its own.

### Prompts

The [`prompts/`](prompts/) folder contains **every Claude prompt used in the
course**, verbatim and in lecture order. See [prompts/README.md](prompts/README.md).

## Running a snapshot

Each `section-XX/` folder is a self-contained Maven project:

```bash
cd section-02
./mvnw spring-boot:run
```

PostgreSQL is required for the sections that use a database (03 onward); see the
project's configuration for connection details.
