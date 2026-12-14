# VoteSpace — Online Voting System

Educational full-stack project for fictional elections. Java 21, Spring Boot 3.5.8, Spring Security (JWT + BCrypt), Spring Data JPA, Hibernate, MySQL, Maven, HTML, CSS and JavaScript. No Node/npm build is needed.

## Quick start (Windows / macOS / Linux)

Install JDK 21 and Apache Maven 3.9+, then extract this ZIP and open a terminal inside `online-voting-system` (the folder containing `pom.xml`). Verify `java -version` and `mvn -version`. An internet connection is needed for Maven's initial dependency download.

### Option A — Demo without MySQL (recommended first)

```sh
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

On Windows PowerShell, quote the Maven argument if necessary:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Open http://localhost:8080 in your browser. The H2 in-memory database resets when the application stops. A fictional student council election and two demo accounts are created automatically.

| Role | Email | Password |
| --- | --- | --- |
| Admin | admin@example.test | AdminDemo!2026 |
| Voter | voter@example.test | VoterDemo!2026 |

### Option B — MySQL (persistent database)

1. Install and start MySQL 8.x. Open MySQL Workbench or the mysql command line as a database administrator.
2. Run `database/setup.sql` after replacing its sample password with your own local database password. Hibernate creates the tables on application startup; `database/schema.sql` is an optional reference.
3. Set the environment variables below in the same terminal, using the password you set in SQL. The sample values are for local classroom demos only.

PowerShell:

```powershell
$env:DB_USER="voting_app"
$env:DB_PASSWORD="LocalVotingDemo!2026"
$env:DEMO_SEED="true"
mvn spring-boot:run
```

macOS/Linux (bash):

```bash
export DB_USER=voting_app
export DB_PASSWORD='LocalVotingDemo!2026'
export DEMO_SEED=true
mvn spring-boot:run
```

Open http://localhost:8080 and use the demo accounts above. The DB URL defaults to `jdbc:mysql://localhost:3306/online_voting`; set `DB_URL` if your host, port or database differs.

For a fresh local database without known demo credentials, omit `DEMO_SEED` (or set it to false) and set `ADMIN_EMAIL` and `ADMIN_PASSWORD` (12–72 UTF-8 bytes) before startup. These create an admin if the email does not exist. They do not modify existing accounts. Demo seed should never be enabled for a publicly accessible installation.

JWT tokens expire after one hour. By default the signing key is randomly generated at startup, invalidating older tokens after restart. Optionally set a strong random `JWT_SECRET` of at least 32 UTF-8 bytes for local persistent development. Never commit secrets. The server binds to loopback by default; the application is intended for local use. Browser tokens live only in memory, so refreshing the entire page requires signing in again.

## How to demonstrate the project

1. Sign in as the demo voter. Select a candidate and confirm the vote.
2. Verify the portal marks that election as voted. You cannot vote twice using the same account.
3. Sign out; sign in as the demo admin. View registered voters and close the student election.
4. Click View results to see totals and percentages. You can also create a new draft, add at least two candidates and open it for voting.
5. Sign out and register another fictional voter account to test a new vote in an open election.

## Layered architecture

```mermaid
flowchart TD
  A[Browser: HTML CSS JS] -->|HTTP JSON + Bearer JWT| B[Spring Security]
  B --> C[REST Controllers]
  C --> D[Service Layer: election rules]
  D --> E[Spring Data JPA Repositories]
  E --> F[Hibernate Entities]
  F --> G[(MySQL / H2)]
```

Database relationships: one election has many candidates and votes; one voter can vote in several elections, once per election; one candidate can receive many votes. A unique constraint on `(election_id, voter_id)` and a transaction with an election row lock guard duplicate votes and races with closing. The service also checks the selected candidate belongs to the election. Only admins can create/open/close elections or manage draft candidates. The tally is exposed only after closing.

## REST API

Authenticated requests require `Authorization: Bearer <token>` (from the login response). JSON bodies use `Content-Type: application/json`.

| Method | Endpoint | Access / body |
| --- | --- | --- |
| POST | /api/auth/register | Public; name, email, password |
| POST | /api/auth/login | Public; email, password |
| GET | /api/auth/me | Authenticated |
| GET | /api/elections | Authenticated |
| POST | /api/elections/{id}/vote | Voter; candidateId |
| GET | /api/elections/{id}/results | Authenticated, closed election only |
| GET | /api/admin/voters | Admin |
| POST | /api/admin/elections | Admin; title, description |
| POST | /api/admin/elections/{id}/candidates | Admin; name, groupName |
| DELETE | /api/admin/elections/{id}/candidates/{candidateId} | Admin, draft only |
| POST | /api/admin/elections/{id}/open | Admin |
| POST | /api/admin/elections/{id}/close | Admin |

The included Postman collection stores JWTs after login and provides a sample admin/voter flow. Import the collection from the `postman` directory. Execute requests in order for a fresh demo. Change sample variables as needed.

## Testing and packaging

```sh
mvn test
mvn clean package
java -jar target/online-voting-system-1.0.0.jar --spring.profiles.active=demo
```

Included H2 integration tests cover registration, authentication, admin-only access, election opening, vote submission, duplicate prevention, closing and result tallying. The source was generated and frontend JavaScript syntax was checked, but Maven was unavailable and external dependencies could not be downloaded in the creation environment. Java compilation and integration tests have **not** been run. No compiled JAR is included. Run the commands locally to verify before submission.

## Limitations and scope

- Designed exclusively for mock elections, not real public or binding elections. The database links voter identity to candidate choice; there is no secret-ballot guarantee. Do not enter real voter personal data.
- Self-registration does not verify identity, eligibility or one-person-one-account. Duplicate prevention is per registered account, not per human.
- No independent audit, tamper-evident ballot ledger, end-to-end verifiability, MFA, production rate limiting, HTTPS termination, password reset, email verification or election-grade availability. No administrator account editing or deletion UI; the admin can list voters and manage elections/candidates.
- Uses `ddl-auto=update` for educational MySQL setup, not migration-managed production deployment. No automated MySQL-specific or concurrency test is included. The demo password and known sample accounts are only for local use.

## Project structure

```
online-voting-system/
  pom.xml
  README.md
  database/       SQL setup and reference schema
  postman/        API collection
  src/main/java/com/example/voting/  Java source
  src/main/resources/               configuration + frontend
  src/test/java/com/example/voting/ integration tests
```
