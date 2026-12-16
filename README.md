# Hibernate Room & Machine Lab

Academic lab: Hibernate CRUD services for rooms and machines using MySQL.

## What this project demonstrates

MachineService and SalleService implement DAO operations. HibernateUtil loads hibernate.cfg.xml. The console demonstration entry point is test.Test; configure its MySQL connection before running.

## Technology

- Java 17 and Maven
- `hibernate-core`
- `mysql-connector-java`
- `javax.persistence-api`
- `junit`

## Repository layout

| Path | Purpose |
| --- | --- |
| [hibernate1/pom.xml](hibernate1/pom.xml) | Build and dependency definitions |
| [hibernate1/src/main/java/](hibernate1/src/main/java/) | Application source |
| [hibernate1/src/main/resources/hibernate.cfg.xml](hibernate1/src/main/resources/hibernate.cfg.xml) | Runtime configuration |

## Local setup

Install a compatible JDK and Maven. Start any database or identity provider described above, then configure the connection locally. Spring Boot datasource values can be overridden with SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD.

Commands below start at the repository root:

```bash
cd hibernate1
mvn clean package -DskipTests
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=test.Test
```

## Verification

Run `mvn test` from `hibernate1`. This invokes the existing Maven test lifecycle; it does not imply that an automated test suite exists. Database-backed integration tests require their configured services. For Spring Boot modules, open http://localhost:8080 after startup and exercise the routes described above.

## Configuration and security

This is an academic learning project. Demonstration accounts, permissive local settings and sample secrets are unsuitable for public deployment. Keep credentials in environment variables or untracked local configuration, and review the dependency versions before deployment. Existing generated files remain tracked until a separate cleanup is approved.
