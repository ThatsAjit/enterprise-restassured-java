# Enterprise HR API Automation (REST Assured + Java, Cucumber BDD)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for the REST API behind the public
[OrangeHRM open-source demo](https://opensource-demo.orangehrmlive.com/). Covers session-based
access control, employee records (list, create, search, personal details, update, delete),
validation errors (duplicate id, missing name, over-long id) and administration (job titles, system users).

The login (Admin / admin123) is the demo's published administrator shown on its login page and lives
in `src/test/resources/config.properties` (`demo.username`, `demo.password`, overridable by
`-Ddemo.username=` or the env vars `DEMO_USERNAME` / `DEMO_PASSWORD`). It is not a secret.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call service
classes (one per API area, the API equivalent of page objects) and share a per-scenario
`ScenarioContext` through PicoContainer. Every scenario's HTTP transcript is attached to the
Cucumber report, and employees or job titles a scenario created are deleted afterwards.

Matching UI frameworks for the same site: `enterprise-selenium-java` and `enterprise-playwright-dotnet`.

Notes:

- OrangeHRM has no token API: the suite performs the web login (CSRF token from `GET /auth/login`,
  form `POST /auth/validate`) and carries the session cookie on every `/api/v2` call through a REST
  Assured `CookieFilter`. The login is asserted through its redirect (dashboard on success, login page on failure).
- The demo is shared and resets regularly. Scenarios create employees with a unique id (max 10
  characters, enforced by the API) and never rely on existing employees.
- Validation failures and unknown ids are both reported as `422 Invalid Parameter` with the offending field names.

## Features and scenarios (22)

| Feature (tag) | Scenario |
|---|---|
| session (`@session`) | Logging in with the demo credentials redirects to the dashboard and opens the API |
| session | Logging in with a wrong password returns to the login page |
| session | API calls without a session are rejected |
| employees (`@employees`) | The employee list is paged and reports the total |
| employees | Creating an employee returns the record with an employee number |
| employees | A created employee can be found by employee id |
| employees | Personal details can be read and updated |
| employees | Deleting an employee removes the record |
| employees | An unknown employee number is reported as an invalid parameter |
| employee-validation (`@validation`) | A duplicate employee id is rejected |
| employee-validation | A missing first name is rejected |
| employee-validation | An employee id longer than ten characters is rejected |
| admin (`@admin`) | Job titles are listed with ids and names |
| admin | A job title can be created and deleted |
| admin | A duplicate job title is rejected |
| admin | The administrator account is listed with the Admin role |
| emergency-contacts (`@contacts`) | An emergency contact can be added to an employee |
| emergency-contacts | The emergency contacts of an employee are listed with a total |
| emergency-contacts | An emergency contact needs a name |
| emergency-contacts | Deleting an emergency contact empties the list |
| emergency-contacts | Employment statuses are listed with ids and names |
| emergency-contacts | Locations are listed with their city and country |

Responses are also validated against JSON schemas in `src/test/resources/schemas`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@admin"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `https://opensource-demo.orangehrmlive.com/web/index.php` |
| Demo account | `-Ddemo.username`, `-Ddemo.password` / `DEMO_USERNAME`, `DEMO_PASSWORD` | the published administrator |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `60` (the shared demo can be slow) |

Reports: `target/cucumber-reports/cucumber.html` (with the HTTP transcript per scenario) and
`cucumber.json`; TestNG output under `target/surefire-reports`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/hr/api/
  config/ConfigReader.java        config.properties + system property / env overrides
  client/ApiClient.java           base request specification + per-scenario cookie jar
  client/TrafficLogFilter.java    records requests and responses for the report
  services/SessionService.java    CSRF token, form login, /pim/myself
  services/EmployeeService.java   /pim/employees and personal-details
  services/AdminService.java      /admin/job-titles, /admin/users
src/test/java/com/hr/api/bdd/
  hooks/Hooks.java                cleanup of created records, transcript attachment
  steps/                          CommonSteps, SessionSteps, EmployeeSteps, AdminSteps
  support/ScenarioContext.java    per-scenario state (services, last response, created ids)
  runners/TestRunner.java         Cucumber + TestNG runner
src/test/resources/
  features/                       session, employees, employee-validation, admin
  schemas/                        employee, employee-list, error
  config.properties
```
