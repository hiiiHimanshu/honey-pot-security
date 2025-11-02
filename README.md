Honeypot IntelliJ Demo (Java 25 + Spring Boot 3.5.x)
================================

Contents:
- Maven project configured for Java 25 and Spring Boot 3.5.x
- Simple honeypot with endpoints: /auth/login (POST), /api/search (GET)
- Interceptor logs events to DB (H2 by default for demo)
- Thymeleaf dashboard prototype (static sample)
- scripts/demo.sh with curl commands to simulate attacks

Quick start (IntelliJ):
1. Ensure JDK 25 is installed and set as Project SDK in IntelliJ.
2. Open the folder as a Maven project (contains pom.xml).
3. Enable Lombok plugin and annotation processing in IDE.
4. Run HoneypotApplication (main class) or use Maven goal: mvn spring-boot:run
5. Open http://localhost:8080
6. Run ./scripts/demo.sh to generate demo events.

To use MySQL instead of H2:
- Update src/main/resources/application.properties with MySQL JDBC URL, username, password.
- Ensure MySQL is running and DB exists or use createDatabaseIfNotExist parameter.

Notes:
- This is an MVP demo package. Payloads are stored raw in the database in this version; consider hashing for privacy in production.
