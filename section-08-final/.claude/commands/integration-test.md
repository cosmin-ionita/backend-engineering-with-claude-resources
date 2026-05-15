# Generate Integration Test

Follow the project's CLAUDE.md for all testing conventions.

Generate an integration test class for: **$ARGUMENTS**

Class: ${ARGUMENTS}IT
Package: matching test package for the class under test
Extends: IntegrationTestBase (already configured with Testcontainers + PostgreSQL)

Requirements:
- At least one test for the happy path
- At least two tests for failure scenarios (invalid input, not found, business rule violations)
- At least one test for edge cases (empty collections, boundary values, concurrent access)
- Use @Transactional on the test class for automatic rollback
- Use AssertJ assertThat() for ALL assertions — no verify()-only tests
- Every test must assert on actual database state or return values, not just that a method was called
- Test naming convention: methodName_scenario_expectedResult

Constraints:
- Test against real database via Testcontainers — no mocks
- No JUnit 4 — use JUnit 5 annotations only
- Use assertThatThrownBy() for exception scenarios
- Constructor injection or @Autowired for test dependencies
