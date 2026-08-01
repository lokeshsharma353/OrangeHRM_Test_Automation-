package org.lokesh;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

public class OrangeHrm {

    WebDriver driver;
    String url = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(url);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(60));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    void logIn() {
        driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("admin123");
        driver.findElement(By.xpath("//button[@type='submit']")).submit();
    }

    void logOut() {
        driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).click();
        driver.findElements(By.xpath("//a[@class='oxd-userdropdown-link']")).get(3).click();
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    @Test(priority = 1, enabled = false)
    public void loginWithWrongPassword() throws InterruptedException {
        driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("1234");
        driver.findElement(By.xpath("//button[@type='submit']")).submit();

        String error = driver.findElement(By.xpath("//p[@class='oxd-text oxd-text--p oxd-alert-content-text']")).getText();
        Thread.sleep(1500);

        Assert.assertEquals(error, "Invalid credentials");
    }

    @Test(priority = 2, enabled = false)
    public void loginWithCorrectPassword() {
        driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("admin123");
        driver.findElement(By.xpath("//button[@type='submit']")).submit();

        String title = driver.getTitle();
        logOut();

        Assert.assertEquals(title, "OrangeHRM");
    }

    @Test(priority = 4, enabled = false)
    public void searchEmployeeByName() throws InterruptedException {
        logIn();

        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();
        driver.findElements(By.tagName("input")).get(1).sendKeys("Radha");
        driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();

        Thread.sleep(5000);
        String result = driver.findElements(By.xpath("//span[@class='oxd-text oxd-text--span']")).get(0).getText();
        System.out.println(result);
        logOut();

        Assert.assertTrue(result.contains("Record Found"));
    }

    @Test(priority = 5, enabled = false)
    public void searchEmployeeById() throws InterruptedException {
        String empId = "0372";
        logIn();

        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();
        driver.findElements(By.tagName("input")).get(2).sendKeys(empId);
        driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();

        Thread.sleep(2000);
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 500)");
        Thread.sleep(2000);

        String actual = "";
        List<WebElement> rows = driver.findElements(By.xpath("//div[@role='row']"));
        if (rows.size() > 1)
            actual = driver.findElement(By.xpath("((//div[@role='row'])[2]/div[@role='cell'])[2]")).getText();

        logOut();
        Assert.assertEquals(actual, empId);
    }

    @Test(priority = 7, enabled = false)
    public void deleteEmployee() throws InterruptedException {
        logIn();

        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        driver.findElement(By.xpath("//a[text()='Employee List']")).click();
        driver.findElements(By.tagName("input")).get(1).sendKeys("Odis");
        driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();

        Thread.sleep(3000);
        driver.findElement(By.xpath("//i[@class='oxd-icon bi-trash']")).click();
        driver.findElement(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--label-danger orangehrm-button-margin']")).click();

        String msg = driver.findElement(By.xpath("(//span[@class='oxd-text oxd-text--span'])[1]")).getText();
        Thread.sleep(5000);
        logOut();

        Assert.assertEquals(msg, "No Records Found");
    }

    @Test(priority = 8, enabled = false)
    public void listEmployees() throws InterruptedException {
        logIn();

        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();
        Thread.sleep(3000);

        List<WebElement> pages = driver.findElements(By.xpath("//ul[@class='oxd-pagination__ul']/li"));

        for (int i = 0; i < pages.size(); i++) {
            try {
                int page = Integer.parseInt(pages.get(i).getText());
                System.out.println("Page: " + page);
                pages.get(i).click();
                Thread.sleep(2000);

                List<WebElement> names = driver.findElements(By.xpath("//div[@class='oxd-table-card']/div/div[4]"));
                for (WebElement name : names)
                    System.out.println(name.getText());

            } catch (NumberFormatException e) {
                System.out.println("skipping non-number page button");
            }
        }

        Thread.sleep(5000);
        logOut();
    }

    @Test(priority = 9, enabled = true)
    public void applyLeave() throws InterruptedException {
        logIn();

        driver.findElement(By.linkText("Leave")).click();
        driver.findElement(By.linkText("Apply")).click();

        // wait for Apply page to fully load
        Thread.sleep(3000);

        // if no leave types available, just logout and skip
        List<WebElement> noLeave = driver.findElements(By.xpath("//*[contains(text(),'No Leave Types with Leave Balance')]"));
        if (!noLeave.isEmpty()) {
            System.out.println("No leave balance available, skipping apply.");
            logOut();
            return;
        }

        // open leave type dropdown and pick CAN-FMLA
        driver.findElement(By.xpath("//i[@class='oxd-icon bi-caret-down-fill oxd-select-text--arrow']")).click();
        driver.findElement(By.xpath("//*[contains(text(),'CAN')]")).click();

        // enter date and comment
        driver.findElement(By.xpath("//div[@class='oxd-date-input']/input")).sendKeys("2024-08-04");
        driver.findElement(By.tagName("textarea")).sendKeys("This is my personal leave");
        Thread.sleep(3000);

        driver.findElement(By.xpath("//button[@type='submit']")).click();
        Thread.sleep(5000);
        logOut();
    }

    @Test(priority = 10, enabled = true)
    public void checkDashboardWidget() throws InterruptedException {
        logIn();

        String widget = driver.findElement(By.xpath("//p[normalize-space()='Time at Work']")).getText();
        Thread.sleep(2000);
        logOut();

        Assert.assertEquals(widget, "Time at Work");
    }

    @Test(priority = 11, enabled = true)
    public void changePasswordPageLoads() throws InterruptedException {
        logIn();

        // open dropdown and click Change Password
        driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).click();
        driver.findElements(By.xpath("//a[@class='oxd-userdropdown-link']")).get(2).click();

        String heading = driver.findElement(By.xpath("//h6[normalize-space()='Update Password']")).getText();
        Thread.sleep(2000);
        logOut();

        Assert.assertEquals(heading, "Update Password");
    }

    @Test(priority = 12, enabled = true)
    public void searchEmployeeByJobTitle() throws InterruptedException {
        logIn();

        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();

        // open Job Title dropdown (index 1) and pick first real option
        driver.findElements(By.xpath("//div[@class='oxd-select-text-input']")).get(1).click();
        driver.findElements(By.xpath("//div[@role='option']/span")).get(1).click();

        driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();
        Thread.sleep(3000);

        String result = driver.findElement(By.xpath("(//span[@class='oxd-text oxd-text--span'])[1]")).getText();
        System.out.println("Result: " + result);
        logOut();

        Assert.assertTrue(result.contains("Record"));
    }

    @Test(priority = 13, enabled = true)
    public void myLeaveTableLoads() throws InterruptedException {
        logIn();

        driver.findElement(By.linkText("Leave")).click();
        driver.findElement(By.linkText("My Leave")).click();
        Thread.sleep(2000);

        boolean visible = driver.findElement(By.xpath("//div[@role='table']")).isDisplayed();
        logOut();

        Assert.assertTrue(visible);
    }

    @Test(priority = 14, enabled = true)
    public void saveEmployeeWithoutLastName() throws InterruptedException {
        logIn();

        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        driver.findElement(By.xpath("//a[text()='Add Employee']")).click();

        // fill only first name and try to save
        driver.findElement(By.xpath("//input[@placeholder='First Name']")).sendKeys("TestOnly");
        driver.findElement(By.xpath("//button[normalize-space()='Save']")).click();
        Thread.sleep(2000);

        String error = driver.findElement(By.xpath("(//span[@class='oxd-text oxd-text--span oxd-input-field-error-message oxd-input-group__message'])[1]")).getText();
        System.out.println("Error: " + error);
        logOut();

        Assert.assertEquals(error, "Required");
    }
}
