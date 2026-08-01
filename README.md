# OrangeHRM Test Automation

Selenium + TestNG automation project for the [OrangeHRM demo application](https://opensource-demo.orangehrmlive.com).

## Tech Stack

| Tool | Version |
|---|---|
| Java | 21 |
| Selenium | 4.18.1 |
| TestNG | 7.7.1 |
| Maven | 3.9.11 |
| Browser | Google Chrome |

## Project Structure

```
HRM/
├── src/
│   └── test/
│       └── java/org/example/
│           └── OrangeHrm.java       # All test cases
├── pom.xml                          # Maven dependencies
├── testng.xml                       # TestNG suite config
└── README.md
```

## Test Cases

| Priority | Test | Status | Description |
|---|---|---|---|
| 1 | `loginWithWrongPassword` | disabled | Login with wrong password and verify error message |
| 2 | `loginWithCorrectPassword` | disabled | Login with correct credentials and verify dashboard title |
| 4 | `searchEmployeeByName` | disabled | Search employee by name and verify record found |
| 5 | `searchEmployeeById` | disabled | Search employee by ID and verify result |
| 7 | `deleteEmployee` | disabled | Delete an employee and verify no records remain |
| 8 | `listEmployees` | disabled | Paginate through employee list and print all names |
| 9 | `applyLeave` | **enabled** | Apply a CAN-FMLA leave request |
| 10 | `checkDashboardWidget` | **enabled** | Verify "Time at Work" widget is on the dashboard |
| 11 | `changePasswordPageLoads` | **enabled** | Open Change Password page and verify heading |
| 12 | `searchEmployeeByJobTitle` | **enabled** | Filter employee list by job title and verify results |
| 13 | `myLeaveTableLoads` | **enabled** | Navigate to My Leave and verify the table is visible |
| 14 | `saveEmployeeWithoutLastName` | **enabled** | Try saving employee without last name and verify validation error |

## Prerequisites

- Java JDK 11 or above installed
- Google Chrome browser installed
- Internet connection (tests run against live demo site)

## How to Run

**Run all tests:**

```bash
mvn test
```

**Run a single test:**

```bash
mvn test -Dtest=OrangeHrm#applyLeave
```

**Enable a disabled test:** change `enabled = false` to `enabled = true` in the `@Test` annotation.

**Test reports** are generated at `target/surefire-reports/` after each run.

## Notes

- Each test gets its own fresh browser (`@BeforeMethod` opens Chrome, `@AfterMethod` closes it)
- A stuck or failed test will never block the next one
- Login credentials: `Admin` / `admin123` (OrangeHRM demo defaults)
- Tests run in priority order — only `enabled = true` tests actually run
- Target URL: `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login`
