package utils;

import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;

/** Small helpers shared by the API tests and the UI tests. */
public final class ApiHelper {

    private ApiHelper() {
    }

    /** Puts the application database back to its 5 starting students and the admin user. */
    public static void resetDatabase() {
        given().baseUri(Config.BASE_URL)
                .when().post("/api/reset")
                .then().statusCode(200);
    }

    /** Logs in through the API and returns the token. */
    public static String login(String username, String password) {
        return given().baseUri(Config.BASE_URL)
                .contentType(ContentType.JSON)
                .body(loginJson(username, password))
                .when().post("/api/login")
                .then().statusCode(200)
                .extract().path("token");
    }

    public static String loginJson(String username, String password) {
        return """
                {"username": "%s", "password": "%s"}
                """.formatted(username, password);
    }

    public static String studentJson(String name, String email, int age, String course) {
        return """
                {"name": "%s", "email": "%s", "age": %d, "course": "%s"}
                """.formatted(name, email, age, course);
    }
}
