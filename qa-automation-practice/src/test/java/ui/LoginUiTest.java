package ui;

import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.Config;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "ui")
public class LoginUiTest extends BaseUiTest {

    public void loginPageIsDisplayed() {
        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.isDisplayed(), "Login button should be visible");
        assertTrue(driver.getTitle().contains("Student Manager"), "Unexpected page title: " + driver.getTitle());
    }

    public void validLoginShowsDashboard() {
        new LoginPage(driver).login(Config.ADMIN_USER, Config.ADMIN_PASS);
        DashboardPage dashboard = new DashboardPage(driver);
        assertEquals(dashboard.getWelcomeText(), "Hello, admin");
    }

    public void wrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(Config.ADMIN_USER, "wrong-password");
        assertEquals(loginPage.getErrorMessage(), "invalid username or password");
    }

    public void emptyCredentialsShowError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("", "");
        assertEquals(loginPage.getErrorMessage(), "invalid username or password");
    }

    public void logoutReturnsToLoginPage() {
        new LoginPage(driver).login(Config.ADMIN_USER, Config.ADMIN_PASS);
        DashboardPage dashboard = new DashboardPage(driver);
        dashboard.getWelcomeText();
        dashboard.logout();
        assertTrue(new LoginPage(driver).isDisplayed(), "Login page should be shown after logout");
    }
}
