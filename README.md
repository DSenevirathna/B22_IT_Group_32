# QA Training App - Test Automation (Cucumber + Selenium + Rest Assured)

## Requirements
JDK 21, IntelliJ IDEA, Google Chrome, Git, MySQL 8, and the QA Training App (Task 3 jar) running on http://localhost:8080

## Run
- Everything:    mvn test
- One module:    mvn test -Dcucumber.filter.tags="@pm"
- API only:      mvn test -Dcucumber.filter.tags="@api"
- Setup check:   mvn test -Dcucumber.filter.tags="@smoke"
Report: target/cucumber-report.html

## Modules
| Member | Module | Package / feature folder | Tag |
|---|---|---|---|
| M1 | Registration | registration | @reg |
| M2 | Category Management | category | @cm |
| M3 | Plant Management | plant | @pm |
| M4 | Sales Management and Dashboard | sales | @sm |
| M5 | User Management and My Purchases | users | @um |
| M6 | Catalog, Plant Details and Buy Plant | catalog | @cp |

See docs/ for the team guidelines.

## Jenkins
- Jenkins builds every branch that has a Jenkinsfile (job: QA-Automation-Branches).
- A branch named feature/<code> runs only its own module tag (for example feature/pm runs @pm and not @known-bug).
- main runs everything except @known-bug.
- Do not edit the Jenkinsfile; ask M3.
- Jenkins needs MySQL and the QA app running on http://localhost:8080.
