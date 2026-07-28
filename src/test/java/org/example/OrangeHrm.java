package org.example;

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

	public String baseUrl = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
	public WebDriver driver;

	@BeforeMethod
	public void setup()
	{
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		driver.get(baseUrl);
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(60));
		System.out.println("Browser opened and navigated to OrangeHRM");
	}

	@AfterMethod
	public void tearDown()
	{
		if (driver != null)
		{
			driver.quit();
			System.out.println("Browser closed");
		}
	}

	// Test 1 - try logging in with wrong password and check error message
	@Test(priority = 1)
	public void doLoginWithInvalidCredential() throws InterruptedException
	{
		// enter username
		driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");

		// enter wrong password
		driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("1234");

		// click login button
		driver.findElement(By.xpath("//button[@type='submit']")).submit();

		// get the error message shown on screen
		String actualMessage = driver.findElement(By.xpath("//p[@class='oxd-text oxd-text--p oxd-alert-content-text']")).getText();

		System.out.println("Error message: " + actualMessage);
		Assert.assertEquals("Invalid credentials", actualMessage);

		Thread.sleep(1500);
	}

	// Test 2 - login with correct credentials and verify dashboard loads
	@Test(priority = 2)
	public void loginWithValidCredential()
	{
		// enter valid username and password
		driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");
		driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("admin123");
		driver.findElement(By.xpath("//button[@type='submit']")).submit();

		// check page title to confirm login was successful
		String pageTitle = driver.getTitle();
		System.out.println("Page title after login: " + pageTitle);

		Assert.assertEquals("OrangeHRM", pageTitle);
		logOut();
	}

	// Test 3 - add a new employee with first and last name then verify
	@Test(priority = 3)
	public void addEmployee() throws InterruptedException
	{
		logIn();

		// go to PIM > Add Employee
		driver.findElement(By.xpath("//span[text()='PIM']")).click();
		driver.findElement(By.xpath("//a[text()='Add Employee']")).click();

		// fill in employee details
		driver.findElement(By.xpath("//input[@placeholder='First Name']")).sendKeys("Radha");
		driver.findElement(By.xpath("//input[@placeholder='Last Name']")).sendKeys("Gupta");

		// save the employee
		driver.findElement(By.xpath("//button[normalize-space()='Save']")).click();

		// after saving, personal details page should open
		String confirmationMessage = driver.findElement(By.xpath("//h6[normalize-space()='Personal Details']")).getText();

		if (confirmationMessage.contains("Personal Details"))
			System.out.println("Employee added successfully!");
		else
			System.out.println("Something went wrong while adding employee.");

		Assert.assertEquals("Personal Details", confirmationMessage);
		logOut();
	}

	// Test 4 - search for an employee by name and check if record is found
	@Test(priority = 4)
	public void searchEmployeeByName() throws InterruptedException
	{
		logIn();

		// go to PIM > Employee List
		driver.findElement(By.xpath("//span[text()='PIM']")).click();
		driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();

		// type employee name in the search box (index 1 is the name field)
		driver.findElements(By.tagName("input")).get(1).sendKeys("Admin");

		// click search
		driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();

		Thread.sleep(5000);

		// get the result count text e.g. "1 Record Found"
		List<WebElement> resultText = driver.findElements(By.xpath("//span[@class='oxd-text oxd-text--span']"));
		String actualMessage = resultText.get(0).getText();
		System.out.println("Search result: " + actualMessage);

		Assert.assertTrue(actualMessage.contains("Record Found"));
		logOut();
	}

	// Test 5 - search for an employee using their employee ID
	@Test(priority = 5)
	public void searchEmployeeById() throws InterruptedException
	{
		String empId = "0372";
		String actualEmpId = "";

		logIn();

		// go to PIM > Employee List
		driver.findElement(By.xpath("//span[text()='PIM']")).click();
		driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();

		// type employee ID in the ID field (index 2)
		driver.findElements(By.tagName("input")).get(2).sendKeys(empId);

		// click search
		driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();

		Thread.sleep(2000);

		// scroll down a bit so the results are visible
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("window.scrollBy(0, 500)");

		Thread.sleep(2000);

		// check if any rows came back
		List<WebElement> rows = driver.findElements(By.xpath("//div[@role='row']"));
		if (rows.size() > 1)
		{
			// get the employee ID from the second column of the first result row
			actualEmpId = driver.findElement(By.xpath("((//div[@role='row'])[2]/div[@role='cell'])[2]")).getText();
			System.out.println("Found employee ID: " + actualEmpId);
		}

		Assert.assertEquals(empId, actualEmpId);
		logOut();
	}

	// Test 6 - delete an employee and verify no records remain
	@Test(priority = 6)
	public void deleteEmployee() throws InterruptedException
	{
		logIn();

		// go to PIM > Employee List
		driver.findElement(By.xpath("//span[text()='PIM']")).click();
		driver.findElement(By.xpath("//a[text()='Employee List']")).click();

		// search for the employee to delete
		driver.findElements(By.tagName("input")).get(1).sendKeys("Odis");
		driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();

		Thread.sleep(3000);

		// click the trash/delete icon on the result
		driver.findElement(By.xpath("//i[@class='oxd-icon bi-trash']")).click();

		// confirm deletion in the popup
		driver.findElement(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--label-danger orangehrm-button-margin']")).click();

		// verify no records are left
		String msg = driver.findElement(By.xpath("(//span[@class='oxd-text oxd-text--span'])[1]")).getText();
		System.out.println("After delete: " + msg);

		Assert.assertEquals(msg, "No Records Found");

		Thread.sleep(1000);
		logOut();
	}

	// Test 7 - go through each page of the employee list and print last names
	@Test(priority = 7)
	public void listEmployees() throws InterruptedException
	{
		logIn();

		// go to PIM > Employee List
		driver.findElement(By.xpath("//span[text()='PIM']")).click();
		driver.findElement(By.xpath("//a[normalize-space()='Employee List']")).click();

		Thread.sleep(3000);

		// count how many page number buttons exist in the pagination
		int totalPages = driver.findElements(By.xpath("//ul[@class='oxd-pagination__ul']/li/button[not(@disabled)]")).size();
		System.out.println("Total pages found: " + totalPages);

		for (int i = 1; i <= totalPages; i++)
		{
			try
			{
				// click the page number button directly by its text
				WebElement pageBtn = driver.findElement(By.xpath("//ul[@class='oxd-pagination__ul']/li/button[text()='" + i + "']"));
				System.out.println("--- Page " + i + " ---");
				pageBtn.click();

				Thread.sleep(2000);

				// print last name from each employee row on this page
				List<WebElement> empList = driver.findElements(By.xpath("//div[@class='oxd-table-card']/div/div[4]"));
				for (WebElement emp : empList)
				{
					System.out.println(emp.getText());
				}
			}
			catch (Exception e)
			{
				System.out.println("Page " + i + " not available, stopping.");
				break;
			}
		}

		logOut();
	}

	// Test 8 - apply a leave request for the admin user
	@Test(priority = 8)
	public void applyLeave() throws InterruptedException
	{
		logIn();

		// go to Leave > Apply
		driver.findElement(By.linkText("Leave")).click();
		driver.findElement(By.linkText("Apply")).click();

		// wait for the page to fully load before interacting
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-form-loader")));

		// open the leave type dropdown and select CAN-FMLA
		driver.findElement(By.xpath("//div[@class='oxd-select-text oxd-select-text--active']")).click();
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='listbox']")))
			.findElement(By.xpath("//*[contains(text(),'CAN')]")).click();

		// enter the from date (MM/DD/YYYY format)
		WebElement dateInput = driver.findElement(By.xpath("//div[@class='oxd-date-input']/input"));
		((JavascriptExecutor) driver).executeScript("arguments[0].value=''", dateInput);
		dateInput.sendKeys("08/04/2024");
		dateInput.sendKeys("\t"); // tab out so the field registers the date

		Thread.sleep(1000);

		// add a comment
		driver.findElement(By.tagName("textarea")).sendKeys("This is my personal leave");

		Thread.sleep(2000);

		// submit the leave request
		driver.findElement(By.xpath("//button[@type='submit']")).click();

		Thread.sleep(5000);
		logOut();
	}

	// helper - log in with admin credentials
	public void logIn()
	{
		driver.findElement(By.xpath("//input[@placeholder='Username']")).sendKeys("Admin");
		driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("admin123");
		driver.findElement(By.xpath("//button[@type='submit']")).submit();
	}

	// helper - log out from the top right user menu
	public void logOut()
	{
		// click on the username to open the dropdown
		driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).click();

		// get all dropdown links and click Logout (index 3)
		List<WebElement> dropdownLinks = driver.findElements(By.xpath("//a[@class='oxd-userdropdown-link']"));
		dropdownLinks.get(3).click();
	}
}
