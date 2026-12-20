package api;

import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ApiHelper;
import utils.Config;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

/** API tests for the Student Manager app. The app must be running (python server.py). */
@Test(groups = "api")
public class StudentApiTest {

    private String token;

    @BeforeClass
    public void setUp() {
        ApiHelper.resetDatabase();
        token = ApiHelper.login(Config.ADMIN_USER, Config.ADMIN_PASS);
    }

    /** A request that already has the JSON content type and the login token. */
    private RequestSpecification authed() {
        return given().baseUri(Config.BASE_URL)
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token);
    }

    private String uniqueEmail() {
        return "auto" + System.nanoTime() + "@example.com";
    }

    public void healthCheckReturnsOk() {
        given().baseUri(Config.BASE_URL)
                .when().get("/api/health")
                .then().statusCode(200)
                .body("status", equalTo("ok"));
    }

    public void loginWithWrongPasswordReturns401() {
        given().baseUri(Config.BASE_URL)
                .contentType(ContentType.JSON)
                .body(ApiHelper.loginJson("admin", "wrong-password"))
                .when().post("/api/login")
                .then().statusCode(401)
                .body("error", containsString("invalid"));
    }

    public void listWithoutTokenReturns401() {
        given().baseUri(Config.BASE_URL)
                .when().get("/api/students")
                .then().statusCode(401);
    }

    public void listStudentsContainsStartingData() {
        authed()
                .when().get("/api/students")
                .then().statusCode(200)
                .body("total", greaterThanOrEqualTo(5))
                .body("items.name", hasItem("Asha Verma"));
    }

    public void statsReturnsCounts() {
        authed()
                .when().get("/api/stats")
                .then().statusCode(200)
                .body("total", greaterThanOrEqualTo(5))
                .body("by_course", notNullValue());
    }

    public void createUpdateDeleteLifecycle() {
        String email = uniqueEmail();

        // Create
        int id = authed()
                .body(ApiHelper.studentJson("Lifecycle User", email, 30, "Testing"))
                .when().post("/api/students")
                .then().statusCode(201)
                .body("name", equalTo("Lifecycle User"))
                .body("status", equalTo("active"))
                .extract().path("id");

        // Read
        authed()
                .when().get("/api/students/" + id)
                .then().statusCode(200)
                .body("email", equalTo(email));

        // Update (PUT needs all fields)
        String updated = """
                {"name": "Lifecycle Updated", "email": "%s", "age": 31, "course": "Java", "status": "inactive"}
                """.formatted(email);
        authed()
                .body(updated)
                .when().put("/api/students/" + id)
                .then().statusCode(200)
                .body("age", equalTo(31))
                .body("status", equalTo("inactive"));

        // Delete, then confirm it is gone
        authed()
                .when().delete("/api/students/" + id)
                .then().statusCode(204);
        authed()
                .when().get("/api/students/" + id)
                .then().statusCode(404);
    }

    public void duplicateEmailReturns409() {
        String email = uniqueEmail();

        int id = authed()
                .body(ApiHelper.studentJson("Dup One", email, 22, "Python"))
                .when().post("/api/students")
                .then().statusCode(201)
                .extract().path("id");

        authed()
                .body(ApiHelper.studentJson("Dup Two", email, 23, "Java"))
                .when().post("/api/students")
                .then().statusCode(409)
                .body("error", containsString("already exists"));

        authed()
                .when().delete("/api/students/" + id)
                .then().statusCode(204);
    }

    @DataProvider(name = "invalidStudents")
    public Object[][] invalidStudents() {
        return new Object[][]{
                {"name too short", ApiHelper.studentJson("A", "valid@example.com", 20, "Python")},
                {"invalid email", ApiHelper.studentJson("Valid Name", "not-an-email", 20, "Python")},
                {"age below minimum", ApiHelper.studentJson("Valid Name", "valid@example.com", 4, "Python")},
                {"age above maximum", ApiHelper.studentJson("Valid Name", "valid@example.com", 101, "Python")},
                {"unknown course", ApiHelper.studentJson("Valid Name", "valid@example.com", 20, "Cooking")},
        };
    }

    @Test(dataProvider = "invalidStudents")
    public void invalidStudentReturns400(String caseName, String body) {
        authed()
                .body(body)
                .when().post("/api/students")
                .then().statusCode(400)
                .body("errors", notNullValue());
    }

    public void unknownStudentReturns404() {
        authed()
                .when().get("/api/students/99999")
                .then().statusCode(404);
    }
}
