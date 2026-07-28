# OrangeHRM Test Automation — Deep Documentation

This document explains everything about this project from scratch — what it is, how it was built, how every piece of code works, and how to run it. Written so anyone can understand it even if they are new to Selenium.

---

## Table of Contents

1. [What is this project?](#1-what-is-this-project)
2. [Tools and Technologies Used](#2-tools-and-technologies-used)
3. [How the Project was Created](#3-how-the-project-was-created)
4. [Project Structure Explained](#4-project-structure-explained)
5. [pom.xml Explained](#5-pomxml-explained)
6. [testng.xml Explained](#6-testngxml-explained)
7. [OrangeHrm.java — Full Code Walkthrough](#7-orangehrmjava--full-code-walkthrough)
8. [Each Test Case Explained in Detail](#8-each-test-case-explained-in-detail)
9. [How to Run the Project](#9-how-to-run-the-project)
10. [What Happens When Tests Run](#10-what-happens-when-tests-run)
11. [Common Errors and Fixes](#11-common-errors-and-fixes)

---

## 1. What is this project?

This is a **test automation project** for the OrangeHRM web application.

- **OrangeHRM** is a Human Resource Management system. There is a free demo version available at:
  `https://opensource-demo.orangehrmlive.com`
- Instead of manually clicking through the website to test it, we wrote Java code that controls a Chrome browser automatically and performs all the actions a human tester would do.
- The code checks if the application behaves correctly and reports pass or fail.

This type of testing is called **UI Automation Testing** or **End-to-End Testing**.

---

## 2. Tools and Technologies Used

| Tool | What it does |
|---|---|
| **Java** | The programming language we write tests in |
| **Selenium WebDriver** | A library that lets Java control a browser (click, type, read text etc.) |
| **TestNG** | A testing framework that runs our test methods and reports results |
| **Maven** | A build tool that downloads dependencies and runs the project |
| **ChromeDriver** | A driver that connects Selenium to the Chrome browser |
| **Google Chrome** | The browser that gets automated |

### Why Selenium?
Selenium is the most popular browser automation tool. It supports all major browsers and works with Java, Python, C# and more. It lets you find elements on a webpage and interact with them just like a real user would.

### Why TestNG?
TestNG (Test Next Generation) gives us:
- `@Test` annotation to mark a method as a test
- `@BeforeMethod` / `@AfterMethod` to run setup and cleanup before/after each test
- Priority ordering so tests run in a specific sequence
- Detailed HTML reports after the run

---

## 3. How the Project was Created

### Step 1 — Create a Maven Project
The project was created as a **Maven project** in an IDE (IntelliJ or Eclipse).

Maven projects follow a standard folder structure and use a `pom.xml` file to manage all dependencies (libraries your code needs).

### Step 2 — Add Dependencies in pom.xml
We added two main dependencies:
- `selenium-java` — gives us all Selenium classes
- `testng` — gives us the testing framework

Maven automatically downloads these from the internet the first time you build.

### Step 3 — Configure maven-surefire-plugin
By default Maven does not know how to run TestNG tests. We added the `maven-surefire-plugin` in `pom.xml` and pointed it to `testng.xml` so it knows which tests to run.

### Step 4 — Create testng.xml
This file tells TestNG which class contains our tests. Without this file, the surefire plugin would not find the tests.

### Step 5 — Write the Test Class
We created `OrangeHrm.java` inside `src/test/java/org/example/` and wrote all 8 test methods inside it.

---

## 4. Project Structure Explained

```
HRM/
├── src/
│   ├── main/
│   │   └── java/org/example/
│   │       └── App.java              ← default file, not used
│   └── test/
│       └── java/org/example/
│           └── OrangeHrm.java        ← ALL our test code lives here
├── target/                           ← compiled classes and reports (auto-generated)
├── pom.xml                           ← project config and dependencies
├── testng.xml                        ← tells TestNG which tests to run
└── README.md                         ← project overview
```

- `src/main` — for application source code (not used here, this is a test-only project)
- `src/test` — for test code, this is where `OrangeHrm.java` lives
- `target/` — Maven puts compiled `.class` files and test reports here after running
- `pom.xml` — the heart of a Maven project, defines everything
- `testng.xml` — the TestNG suite configuration

---

## 5. pom.xml Explained

```xml
<groupId>org.example</groupId>
<artifactId>HRM</artifactId>
<version>1.0-SNAPSHOT</version>
```
This is the project identity. `groupId` is like a namespace, `artifactId` is the project name.

```xml
<maven.compiler.source>11</maven.compiler.source>
<maven.compiler.target>11</maven.compiler.target>
```
Tells Maven to compile the code using Java 11 syntax. Even though Java 21 is installed, we target Java 11 for compatibility.

```xml
<plugin>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>3.1.2</version>
  <configuration>
    <suiteXmlFiles>
      <suiteXmlFile>testng.xml</suiteXmlFile>
    </suiteXmlFiles>
  </configuration>
</plugin>
```
This plugin runs the tests when you do `mvn test`. We tell it to use `testng.xml` as the test suite definition.

```xml
<dependency>
  <groupId>org.seleniumhq.selenium</groupId>
  <artifactId>selenium-java</artifactId>
  <version>4.18.1</version>
</dependency>
```
Downloads Selenium 4.18.1 and all its sub-libraries automatically.

```xml
<dependency>
  <groupId>org.testng</groupId>
  <artifactId>testng</artifactId>
  <version>7.7.1</version>
  <scope>test</scope>
</dependency>
```
Downloads TestNG 7.7.1. The `scope=test` means it is only available during testing, not in production builds.

---

## 6. testng.xml Explained

```xml
<suite name="OrangeHRM Suite">
    <test name="OrangeHRM Tests">
        <classes>
            <class name="org.example.OrangeHrm"/>
        </classes>
    </test>
</suite>
```

- `<suite>` — the top level container, one suite can have many tests
- `<test>` — a group of test classes
- `<class>` — points to our Java class `OrangeHrm` in the `org.example` package

When Maven runs, it reads this file and tells TestNG to execute all `@Test` methods found in `OrangeHrm.java`.

---

## 7. OrangeHrm.java — Full Code Walkthrough

### Package and Imports

```java
package org.example;
```
Declares which package this class belongs to. Must match the folder path `src/test/java/org/example/`.

```java
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
```
- `By` — used to locate elements on the page (by xpath, id, tag name etc.)
- `WebDriver` — the main interface to control the browser
- `WebElement` — represents a single HTML element on the page
- `ChromeDriver` — the Chrome-specific implementation of WebDriver

```java
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
```
Used for **explicit waits** — waiting for a specific condition before proceeding (e.g. wait until a loader disappears).

```java
import org.testng.Assert;
import org.testng.annotations.*;
```
- `Assert` — used to verify expected vs actual values. If they don't match, the test fails.
- `annotations.*` — imports `@Test`, `@BeforeMethod`, `@AfterMethod` etc.

---

### Class Fields

```java
public String baseUrl = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
public WebDriver driver;
```
- `baseUrl` — the URL we open at the start of every test
- `driver` — the browser instance. Declared here so all methods in the class can use it.

---

### @BeforeMethod — setup()

```java
@BeforeMethod
public void setup()
{
    driver = new ChromeDriver();
    driver.manage().window().maximize();
    driver.get(baseUrl);
    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(60));
}
```

`@BeforeMethod` means this runs **before every single test method**.

- `new ChromeDriver()` — opens a fresh Chrome browser window
- `window().maximize()` — maximizes the window so all elements are visible
- `driver.get(baseUrl)` — navigates to the OrangeHRM login page
- `implicitlyWait(60 seconds)` — tells Selenium to wait up to 60 seconds when looking for an element before throwing an error. This handles slow page loads.

Each test gets its own fresh browser. This prevents one test's failure from affecting the next test.

---

### @AfterMethod — tearDown()

```java
@AfterMethod
public void tearDown()
{
    if (driver != null)
    {
        driver.quit();
    }
}
```

`@AfterMethod` runs **after every single test method**, whether it passed or failed.

- `driver.quit()` — closes the browser and ends the ChromeDriver process completely
- The `if (driver != null)` check prevents a NullPointerException if setup failed

---

### How Selenium Finds Elements — XPath Explained

Throughout the code we use `By.xpath(...)` to find elements. XPath is a way to locate HTML elements.

Examples used in this project:

| XPath | What it finds |
|---|---|
| `//input[@placeholder='Username']` | An input field whose placeholder text is "Username" |
| `//button[@type='submit']` | A button with type="submit" |
| `//span[text()='PIM']` | A span element whose text is exactly "PIM" |
| `//a[normalize-space()='Employee List']` | A link whose trimmed text is "Employee List" |
| `//p[@class='oxd-text oxd-text--p oxd-alert-content-text']` | A paragraph with that exact class |
| `(//div[@role='row'])[2]` | The second div that has role="row" |

`normalize-space()` trims leading/trailing whitespace before comparing — useful when the text has extra spaces in the HTML.

---

### logIn() and logOut() Helper Methods

```java
public void logIn()
{
    driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");
    driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("admin123");
    driver.findElement(By.xpath("//button[@type='submit']")).submit();
}
```
A reusable helper that logs in with the default admin credentials. Called at the start of most tests so we don't repeat the same 3 lines everywhere.

```java
public void logOut()
{
    driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).click();
    List<WebElement> dropdownLinks = driver.findElements(By.xpath("//a[@class='oxd-userdropdown-link']"));
    dropdownLinks.get(3).click();
}
```
- Clicks the username in the top right corner to open the dropdown menu
- Gets all links in the dropdown as a list
- Clicks index 3 which is the "Logout" link (0=About, 1=Support, 2=Change Password, 3=Logout)

---

## 8. Each Test Case Explained in Detail

---

### Test 1 — doLoginWithInvalidCredential (Priority 1)

**Purpose:** Verify that logging in with a wrong password shows an error message.

**Steps:**
1. Type "Admin" in the username field
2. Type "1234" (wrong password) in the password field
3. Click the login button
4. Read the error message that appears
5. Assert it says "Invalid credentials"

**What we are testing:** The application correctly rejects bad credentials and shows the right error message.

**Key code:**
```java
String actualMessage = driver.findElement(
    By.xpath("//p[@class='oxd-text oxd-text--p oxd-alert-content-text']")
).getText();
Assert.assertEquals("Invalid credentials", actualMessage);
```
`getText()` reads the visible text of the element. `Assert.assertEquals(expected, actual)` fails the test if they don't match.

---

### Test 2 — loginWithValidCredential (Priority 2)

**Purpose:** Verify that logging in with correct credentials lands on the dashboard.

**Steps:**
1. Type "Admin" and "admin123"
2. Click login
3. Get the browser tab title
4. Assert it equals "OrangeHRM"
5. Log out

**What we are testing:** Successful login redirects to the correct page.

**Key code:**
```java
String pageTitle = driver.getTitle();
Assert.assertEquals("OrangeHRM", pageTitle);
```
`driver.getTitle()` returns the text shown in the browser tab.

---

### Test 3 — addEmployee (Priority 3)

**Purpose:** Add a new employee named "Radha Gupta" and verify the profile page opens.

**Steps:**
1. Log in
2. Click PIM in the top navigation
3. Click "Add Employee"
4. Type "Radha" in First Name field
5. Type "Gupta" in Last Name field
6. Click Save
7. Verify the "Personal Details" heading appears (confirms employee was created)
8. Log out

**What we are testing:** The add employee form works and saves correctly.

**Key code:**
```java
driver.findElement(By.xpath("//input[@placeholder='First Name']")).sendKeys("Radha");
driver.findElement(By.xpath("//input[@placeholder='Last Name']")).sendKeys("Gupta");
driver.findElement(By.xpath("//button[normalize-space()='Save']")).click();

String confirmationMessage = driver.findElement(
    By.xpath("//h6[normalize-space()='Personal Details']")
).getText();
Assert.assertEquals("Personal Details", confirmationMessage);
```

---

### Test 4 — searchEmployeeByName (Priority 4)

**Purpose:** Search for an employee by name and verify at least one record is found.

**Steps:**
1. Log in
2. Go to PIM > Employee List
3. Type "Admin" in the name search field (index 1 among all inputs on the page)
4. Click Search
5. Wait 5 seconds for results to load
6. Read the result count text (e.g. "1 Record Found")
7. Assert it contains "Record Found"
8. Log out

**Why index 1?** The Employee List page has multiple input fields. Index 0 is something else, index 1 is the employee name search box. We use `findElements` (plural) to get all inputs and pick the right one by position.

**Key code:**
```java
driver.findElements(By.tagName("input")).get(1).sendKeys("Admin");
List<WebElement> resultText = driver.findElements(By.xpath("//span[@class='oxd-text oxd-text--span']"));
String actualMessage = resultText.get(0).getText();
Assert.assertTrue(actualMessage.contains("Record Found"));
```

---

### Test 5 — searchEmployeeById (Priority 5)

**Purpose:** Search for an employee using their ID number and verify the correct ID appears in results.

**Steps:**
1. Log in
2. Go to PIM > Employee List
3. Type "0372" in the employee ID field (index 2)
4. Click Search
5. Wait 2 seconds
6. Scroll down 500px so results are in view
7. Wait 2 more seconds
8. Read the ID from the first result row
9. Assert it matches "0372"
10. Log out

**Key code:**
```java
JavascriptExecutor js = (JavascriptExecutor) driver;
js.executeScript("window.scrollBy(0, 500)");

List<WebElement> rows = driver.findElements(By.xpath("//div[@role='row']"));
if (rows.size() > 1)
{
    actualEmpId = driver.findElement(
        By.xpath("((//div[@role='row'])[2]/div[@role='cell'])[2]")
    ).getText();
}
```
`JavascriptExecutor` lets us run JavaScript directly in the browser — here used to scroll the page. The XPath `((//div[@role='row'])[2]/div[@role='cell'])[2]` means: take the 2nd row, then take the 2nd cell inside it.

---

### Test 6 — deleteEmployee (Priority 6)

**Purpose:** Search for employee "Odis", delete them, and verify "No Records Found" appears.

**Steps:**
1. Log in
2. Go to PIM > Employee List
3. Search for "Odis"
4. Wait 3 seconds for results
5. Click the trash icon to delete
6. Click "Yes, Delete" in the confirmation popup
7. Read the result message
8. Assert it says "No Records Found"
9. Log out

**Key code:**
```java
driver.findElement(By.xpath("//i[@class='oxd-icon bi-trash']")).click();
driver.findElement(By.xpath(
    "//button[@class='oxd-button oxd-button--medium oxd-button--label-danger orangehrm-button-margin']"
)).click();

String msg = driver.findElement(
    By.xpath("(//span[@class='oxd-text oxd-text--span'])[1]")
).getText();
Assert.assertEquals(msg, "No Records Found");
```

---

### Test 7 — listEmployees (Priority 7)

**Purpose:** Go through every page of the employee list and print all employee last names to the console.

**Steps:**
1. Log in
2. Go to PIM > Employee List
3. Wait 3 seconds for the list to load
4. Count how many numbered page buttons exist in the pagination bar
5. Loop through each page number:
   - Find the button for that page number fresh each time (avoids stale element errors)
   - Click it
   - Wait 2 seconds
   - Find all employee name cells and print each one
6. Log out

**Why re-fetch the button each iteration?**
After clicking a page, the DOM (HTML structure) refreshes. If we stored all buttons in a list before clicking, those references become "stale" and throw a `StaleElementReferenceException`. By finding the button fresh each time using its text, we always get a live reference.

**Key code:**
```java
int totalPages = driver.findElements(
    By.xpath("//ul[@class='oxd-pagination__ul']/li/button[not(@disabled)]")
).size();

for (int i = 1; i <= totalPages; i++)
{
    WebElement pageBtn = driver.findElement(
        By.xpath("//ul[@class='oxd-pagination__ul']/li/button[text()='" + i + "']")
    );
    pageBtn.click();
    Thread.sleep(2000);

    List<WebElement> empList = driver.findElements(
        By.xpath("//div[@class='oxd-table-card']/div/div[4]")
    );
    for (WebElement emp : empList)
    {
        System.out.println(emp.getText());
    }
}
```

---

### Test 8 — applyLeave (Priority 8)

**Purpose:** Submit a leave application for the Admin user.

**Steps:**
1. Log in
2. Click "Leave" in the top navigation
3. Click "Apply" in the sub-menu
4. Wait for the form loader overlay to disappear (explicit wait)
5. Click the Leave Type dropdown
6. Wait for the dropdown list to appear, then select the option containing "CAN" (CAN-FMLA)
7. Clear the date input using JavaScript, then type the date "08/04/2024"
8. Press Tab to trigger the date field's validation
9. Wait 1 second
10. Type a comment in the textarea
11. Wait 2 seconds
12. Click the Apply/Submit button
13. Wait 5 seconds for confirmation
14. Log out

**Why use WebDriverWait here?**
The Apply page has a loading spinner (`oxd-form-loader`) that appears briefly after navigation. If we click the dropdown while the spinner is covering it, we get `ElementClickInterceptedException`. The explicit wait pauses until the spinner is gone.

**Why use JavaScript to set the date?**
OrangeHRM's date input has custom validation that rejects certain keyboard input formats. Using JavaScript to clear the field first and then sending keys in `MM/DD/YYYY` format is the most reliable approach.

**Key code:**
```java
new WebDriverWait(driver, Duration.ofSeconds(15))
    .until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-form-loader")));

driver.findElement(By.xpath("//div[@class='oxd-select-text oxd-select-text--active']")).click();
new WebDriverWait(driver, Duration.ofSeconds(10))
    .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='listbox']")))
    .findElement(By.xpath("//*[contains(text(),'CAN')]")).click();

WebElement dateInput = driver.findElement(By.xpath("//div[@class='oxd-date-input']/input"));
((JavascriptExecutor) driver).executeScript("arguments[0].value=''", dateInput);
dateInput.sendKeys("08/04/2024");
dateInput.sendKeys("\t");
```

---

## 9. How to Run the Project

### Prerequisites
- Java JDK 11 or above installed
- Google Chrome browser installed
- Internet connection

### Run all tests

```bash
mvn test
```

Or using the full Maven path on this machine:

```
cmd /c "C:\Users\jangi\.m2\wrapper\dists\apache-maven-3.9.11-bin\6mqf5t809d9geo83kj4ttckcbc\apache-maven-3.9.11\bin\mvn.cmd" test
```

### Run a single test

```bash
mvn test -Dtest=OrangeHrm#applyLeave
```

### Run from IDE
- Right-click `OrangeHrm.java` → Run As → TestNG Test
- Or right-click `testng.xml` → Run As → TestNG Suite

### View Reports
After running, open:
```
target/surefire-reports/index.html
```
This shows a full HTML report of which tests passed and failed.

---

## 10. What Happens When Tests Run

1. Maven reads `pom.xml` and compiles the code
2. Maven surefire plugin reads `testng.xml`
3. TestNG finds all `@Test` methods in `OrangeHrm.java`
4. For each test (in priority order 1 → 8):
   - `@BeforeMethod` runs → Chrome opens, navigates to OrangeHRM login page
   - The test method runs → browser is automated
   - `@AfterMethod` runs → Chrome closes
5. After all tests finish, TestNG generates reports in `target/surefire-reports/`

---

## 11. Common Errors and Fixes

| Error | Cause | Fix |
|---|---|---|
| `ElementClickInterceptedException` | Another element (like a loader) is covering the target | Use `WebDriverWait` to wait for the overlay to disappear |
| `NoSuchElementException` | Element not found on page | Check XPath is correct, increase implicit wait |
| `StaleElementReferenceException` | Element reference became invalid after page refresh | Re-fetch the element inside the loop instead of storing it |
| `NoSuchSessionException` | Browser was closed but test tried to use it | Use `@BeforeMethod`/`@AfterMethod` so each test gets its own browser |
| `AssertionError: expected [true] but found [false]` | The search returned no results | Make sure the employee you are searching for actually exists on the demo site |
| ChromeDriver version mismatch warning | Selenium CDP version doesn't match Chrome version | Add matching `selenium-devtools-vXX` dependency in pom.xml |
