package ui;

import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.Config;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Test(groups = "ui")
public class StudentUiTest extends BaseUiTest {

    private DashboardPage loginAsAdmin() {
        new LoginPage(driver).login(Config.ADMIN_USER, Config.ADMIN_PASS);
        DashboardPage dashboard = new DashboardPage(driver);
        dashboard.getWelcomeText();
        return dashboard;
    }

    public void startingStudentsAreListed() {
        DashboardPage dashboard = loginAsAdmin();
        dashboard.waitForStudent("asha@example.com");
        dashboard.waitForStudent("ravi@example.com");
    }

    public void addAndDeleteStudent() {
        DashboardPage dashboard = loginAsAdmin();
        String email = "ui" + System.nanoTime() + "@example.com";

        dashboard.addStudent("UI Test User", email, 27, "Testing", "active");
        dashboard.waitForMessageContaining("added successfully");
        dashboard.waitForStudent(email);
        assertTrue(dashboard.hasStudent(email), "New student should be in the table");

        dashboard.deleteStudent(email);
        dashboard.waitForMessageContaining("deleted successfully");
        dashboard.waitForStudentGone(email);
        assertFalse(dashboard.hasStudent(email), "Deleted student should be gone");
    }

    public void invalidStudentShowsFormError() {
        DashboardPage dashboard = loginAsAdmin();
        dashboard.addStudent("A", "not-an-email", 20, "Python", "active");
        String error = dashboard.getFormError();
        assertTrue(error.contains("name"), "Expected a name error but got: " + error);
        assertTrue(error.contains("email"), "Expected an email error but got: " + error);
    }

    public void searchFiltersTable() {
        DashboardPage dashboard = loginAsAdmin();
        dashboard.waitForStudent("asha@example.com");
        dashboard.search("asha@example.com");
        dashboard.waitForRowCount(1);
        assertTrue(dashboard.hasStudent("asha@example.com"));
    }
}
