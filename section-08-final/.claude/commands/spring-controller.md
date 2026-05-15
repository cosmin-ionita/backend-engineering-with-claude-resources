# Generate Spring Boot Controller

Follow the project's CLAUDE.md for all coding conventions.

Generate a @RestController for the **$ARGUMENTS** resource.

Package: com.example.orders.controller

Requirements:
- Class name: ${ARGUMENTS}Controller
- Include CRUD endpoints:
  - POST — create a new $ARGUMENTS
  - GET by ID — retrieve a single $ARGUMENTS
  - GET list — retrieve all with optional filtering parameters
- Use @Valid on all request bodies
- Use ProblemDetail (RFC 7807) for all error responses
- Add @Operation annotations for SpringDoc on every endpoint
- Inject the corresponding service interface (${ARGUMENTS}Service) via constructor
- Use ResponseEntity as the return type for all methods

Constraints:
- Do NOT generate the service, repository, or entity — only the controller
- Constructor injection only — no @Autowired
- No Lombok
- Follow RESTful naming conventions for URL paths
