package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;

/** Page Object for the student dashboard (after login). */
public class DashboardPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeText = By.id("welcome");
    private final By logoutButton = By.id("logout-button");
    private final By addButton = By.id("add-button");
    private final By searchInput = By.id("search-input");
    private final By messageText = By.id("message");
    private final By studentRows = By.cssSelector("#student-rows tr");

    private final By nameField = By.id("f-name");
    private final By emailField = By.id("f-email");
    private final By ageField = By.id("f-age");
    private final By courseSelect = By.id("f-course");
    private final By statusSelect = By.id("f-status");
    private final By saveButton = By.id("save-button");
    private final By formError = By.id("form-error");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private By rowFor(String email) {
        return By.xpath("//tbody[@id='student-rows']//tr[td[text()='" + email + "']]");
    }

    private By deleteButtonFor(String email) {
        return By.xpath("//tbody[@id='student-rows']//tr[td[text()='" + email + "']]//button[text()='Delete']");
    }

    public String getWelcomeText() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(welcomeText, "Hello"));
        return driver.findElement(welcomeText).getText();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }

    public void addStudent(String name, String email, int age, String course, String status) {
        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameField)).clear();
        driver.findElement(nameField).sendKeys(name);
        driver.findElement(emailField).clear();
        driver.findElement(emailField).sendKeys(email);
        driver.findElement(ageField).clear();
        driver.findElement(ageField).sendKeys(String.valueOf(age));
        new Select(driver.findElement(courseSelect)).selectByVisibleText(course);
        new Select(driver.findElement(statusSelect)).selectByVisibleText(status);
        driver.findElement(saveButton).click();
    }

    /** Waits until the form shows an error, then returns it. */
    public String getFormError() {
        wait.until(ExpectedConditions.textMatches(formError, Pattern.compile(".+")));
        return driver.findElement(formError).getText();
    }

    public void waitForMessageContaining(String text) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(messageText, text));
    }

    public void waitForStudent(String email) {
        wait.until(ExpectedConditions.presenceOfElementLocated(rowFor(email)));
    }

    public void waitForStudentGone(String email) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowFor(email)));
    }

    public boolean hasStudent(String email) {
        List<?> found = driver.findElements(rowFor(email));
        return !found.isEmpty();
    }

    /** Clicks Delete on the row with this email and accepts the confirmation popup. */
    public void deleteStudent(String email) {
        wait.until(ExpectedConditions.elementToBeClickable(deleteButtonFor(email))).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    public void search(String text) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).clear();
        driver.findElement(searchInput).sendKeys(text);
    }

    public void waitForRowCount(int expected) {
        wait.until(ExpectedConditions.numberOfElementsToBe(studentRows, expected));
    }
}
