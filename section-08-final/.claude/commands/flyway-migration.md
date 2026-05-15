# Generate Flyway Migration

Follow the project's CLAUDE.md for all database conventions.

Generate a Flyway SQL migration for: **$ARGUMENTS**

Steps:
1. Check existing files in src/main/resources/db/migration/ to determine the next version number
2. Create a new migration file with the naming convention: V{next_version}__${ARGUMENTS with spaces replaced by underscores}.sql

Requirements:
- Include a rollback comment at the top of the migration file
- Only generate DDL statements (CREATE TABLE, ALTER TABLE, CREATE INDEX, etc.)
- No DML (INSERT, UPDATE, DELETE) — no seed data
- Use PostgreSQL-compatible syntax
- Column naming: snake_case
- Include NOT NULL constraints where appropriate
- Include appropriate indexes for foreign keys and frequently queried columns
