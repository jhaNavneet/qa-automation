package utils;

/** Settings that can be changed from the command line, e.g. mvn test -DbaseUrl=http://127.0.0.1:5000 -Dheadless=false */
public final class Config {

    private Config() {
    }

    public static final String BASE_URL = System.getProperty("baseUrl", "http://127.0.0.1:5000");
    public static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "true"));

    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "admin123";
}
