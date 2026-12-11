# Tenforce Assessment - Case 2 with Automation Strategy

## Objective

The objective of the automation strategy is to validate the Incident Management application's critical functionality through automated UI testing.

## Automation Scope

The primary automation scenario will cover:

1. Launching the TenForce application.
2. Logging in with valid credentials.
3. Navigating to the **Incident Reports** in the **Incident Management -   Leuven** workspace.
4. searches the Title field for the configured filter, and clicks the Filter icon.
5. Verifying that the incident is displayed with the expected title.
6. Clearing the filter, logging out and let the test lifecycle close the browser.

## Automation Technology

The following technology stack will be used:

- Programming Language: Java
- UI Automation: Selenium WebDriver
- Test Framework: TestNG
- Build Tool: Maven
- Design Pattern: Page Object Model (POM)

## Requirements and configuration

- JDK 17 or newer
- The project-local Maven and JDK in `.tools/`, or compatible installed versions
- Chrome installed locally (the driver is resolved by Selenium Manager)

The application URL and title filter are in `src/test/resources/test-config.properties`. QA credentials are read from the ignored, machine-local `test-config.local.properties` file at the project root. The credentials are not packaged as test resources. Environment variables `TENFORCE_USERNAME` and `TENFORCE_PASSWORD` override the local values when provided.

The username and password are not committed to Git, so another person cloning the repository will not receive them. Credentials are not prompted for interactively: each runner must either create their own `test-config.local.properties` file in the project root with `username=...` and `password=...`, or set both environment variables before running the test. The local properties file is ignored by Git. Do not add real credentials to the tracked `src/test/resources/test-config.properties` file.

## Run the Case 2 test

From the project root in PowerShell:

```powershell
$env:TENFORCE_USERNAME = "your-qa-username"
$env:TENFORCE_PASSWORD = "your-qa-password"
$env:JAVA_HOME = (Resolve-Path .tools/jdk).Path
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
& .tools/maven/bin/mvn.cmd -B test -Dbrowser=chrome -Dtest=IncidentReportsSearchTest
```

Alternatively, save credentials in the ignored root-level `test-config.local.properties` file and omit the two `$env:TENFORCE_...` assignments above. The test does not ask for credentials at runtime.

The command uses this project's Maven and JDK under `.tools/`, so global Maven and Java installations are not required when those project-local tools are present. Since `.tools/` is ignored and is not included in a Git clone, another runner must either install JDK 17+ and Maven and use `mvn test -Dbrowser=chrome -Dtest=IncidentReportsSearchTest`, or provision the local tools before using the command above. Chrome itself must be installed for the default `chrome` browser setting. Selenium Manager resolves the matching browser driver; the driver does not normally need to be installed manually. To use another supported browser, replace `chrome` with `firefox` or `edge` and install that browser.

## Framework choice

Java with Selenium is used to automate the browser-based application, while TestNG provides test execution, assertions, and lifecycle hooks. Maven manages dependencies and supports running this test class directly. The Page Object Model keeps page locators and browser actions separate from the test scenario.

## Architecture

`IncidentReportsSearchTest` contains the Case 2 flow and assertion. `TestConfig` loads the application URL, search term, and local credentials. `LoginPage`, `WelcomePage`, and `IncidentReportsPage` encapsulate the corresponding UI actions. `BasePage` provides shared explicit waits, while `DriverFactory` creates the selected browser and `BaseTest` manages the TestNG lifecycle, ExtentReports, screenshots, and driver shutdown.

## Tools and verification

The project uses Java 17, Maven, Selenium 4, TestNG, ExtentReports, and Chrome. The incident-search scenario and its test logic were provided by me. I used OpenAI Codex to build the framework skeleton and later enhance the framework; I reviewed each step and kept myself involved in the implementation decisions. Codex also assisted with troubleshooting the Selenium flow, and editing the README. The targeted `IncidentReportsSearchTest` previously passed with 1 test, 0 failures, and 0 errors. The current screenshot placement and clear-filter cleanup sequence were changed after that run and have not yet been rerun.

## Validation and Reporting

- ExtentReports HTML: `target/extent-report/index.html`
- Screenshots: `target/screenshots/`
