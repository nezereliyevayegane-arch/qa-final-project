
package config;

public class TestConfig {

    public static String browser() {
        return ConfigReader.get("browser");
    }

    public static String uiUrl() {
        return ConfigReader.get("ui.url");
    }

    public static String apiUrl() {
        return ConfigReader.get("api.url");
    }

    public static String authBaseUrl() {
        return ConfigReader.get("auth.base.url");
    }

    public static String dbUrl() {
        return ConfigReader.get("db.url");
    }

    public static String dbUsername() {
        return ConfigReader.get("db.username");
    }

    public static String dbPassword() {
        return ConfigReader.get("db.password");
    }
}
