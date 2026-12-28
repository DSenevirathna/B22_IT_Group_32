
# QA Training App - Test Automation

Cucumber + Selenium + REST Assured + Allure Report

## Requirements

- JDK 21
- Maven
- IntelliJ IDEA or GitHub Codespaces
- Google Chrome
- Git
- MySQL 8
- QA Training App (Task 3 jar) running on http://localhost:8080

Allure is configured through Maven. No separate Allure installation is required.

## Run Automation Tests

- Everything:    `mvn clean test`
- One module:    `mvn clean test -Dcucumber.filter.tags="@pm"`
- API only:      `mvn clean test -Dcucumber.filter.tags="@api"`
- UI only:       `mvn clean test -Dcucumber.filter.tags="@ui"`
- Setup check:   `mvn clean test -Dcucumber.filter.tags="@smoke"`

## Test Reports

### Cucumber Report

The default Cucumber HTML report is generated at:

`target/cucumber-report.html`

### Allure Report

Allure reporting is centrally configured in the shared automation framework.

Execute the automation tests:

    mvn clean test

Generate and open the Allure Report locally:

    mvn allure:serve

Generate an HTML report without opening a browser:

    mvn allure:report

Report locations:

- Raw results: `target/allure-results/`
- HTML report: `target/site/allure-maven-plugin/`

Allure reports can be generated even when automation tests fail.
Run the report command separately after test execution.

### Allure Report in GitHub Codespaces

Generate the report:

    mvn allure:report

Start the report server:

    python3 -m http.server 8081 --bind 0.0.0.0 --directory target/site/allure-maven-plugin

Open port 8081 from the Codespaces Ports tab and select Open in Browser.

Keep the forwarded port private.

Stop the report server using Ctrl+C.

Note: The QA Training App uses port 8080. Port 8081 is used for viewing the Allure Report to avoid port conflicts.

### Generated Files

Do not commit the following generated directories:

- `target/`
- `.allure/`
- `allure-results/`
- `allure-report/`

## Modules

| Member | Module | Package / feature folder | Tag |
|---|---|---|---|
| M1 | Registration | registration | @reg |
| M2 | Category Management | category | @cm |
| M3 | Plant Management | plant | @pm |
| M4 | Sales Management and Dashboard | sales | @sm |
| M5 | User Management and My Purchases | users | @um |
| M6 | Catalog, Plant Details and Buy Plant | catalog | @cp |

## Module-Specific Test Execution

| Module | Command |
|---|---|
| Registration | `mvn clean test -Dcucumber.filter.tags="@reg"` |
| Category Management | `mvn clean test -Dcucumber.filter.tags="@cm"` |
| Plant Management | `mvn clean test -Dcucumber.filter.tags="@pm"` |
| Sales Management | `mvn clean test -Dcucumber.filter.tags="@sm"` |
| User Management | `mvn clean test -Dcucumber.filter.tags="@um"` |
| Catalog | `mvn clean test -Dcucumber.filter.tags="@cp"` |

After executing the relevant module tests, generate the Allure Report:

    mvn allure:serve

## Team Development Workflow

- Each member works on their own module-specific feature branch.
- Shared framework configurations are maintained in main.
- Keep feature branches updated with the latest main branch.
- Do not modify shared configurations without team coordination.
- Generate and verify module-specific reports before merging.

To update your feature branch, commit or stash unfinished changes, then run:

    git fetch origin
    git merge origin/main

Allure is already configured in the shared framework.
Members do not need to configure it individually.

See docs/ for the team guidelines.

## Jenkins

- Jenkins builds every branch that has a Jenkinsfile (job: QA-Automation-Branches).
- A branch named feature/<code> runs only its own module tag (for example feature/pm runs @pm and not @known-bug).
- main runs everything except @known-bug.
- Do not edit the Jenkinsfile; ask M3.
- Jenkins needs MySQL and the QA app running on http://localhost:8080.
- Allure report publishing in Jenkins will be configured separately.

## Troubleshooting

- Ensure the QA Training App and MySQL are running before executing tests.
- Ensure Maven uses JDK 21.
- Selenium tests in GitHub Codespaces may require headless Chrome configuration.
- If tests fail, check the Allure Report for execution steps and error details.
- Do not run mvn clean before generating a report from existing test results.
