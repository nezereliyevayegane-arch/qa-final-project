
package api;

import config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import org.testng.Assert;

public class AuthApi {

    private static String token;

    public static String loginAndGetToken() {

        // Token artıq varsa, yenidən login etmirik
        if (token != null && !token.isBlank()) {
            return token;
        }

        String email = ConfigReader.get("auth.email");
        String password = ConfigReader.get("auth.password");

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("email", email);
        requestBody.put("password", password);

        Response response = RestAssured.given()
                .baseUri(ConfigReader.get("auth.base.url"))
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post("/login");

        System.out.println("Login Status Code: " + response.getStatusCode());

        Assert.assertEquals(
                response.getStatusCode(),
                200,
                "Authentication failed!"
        );

        token = response.jsonPath().getString("token");

        Assert.assertNotNull(token, "Token was not returned!");
        Assert.assertFalse(token.isBlank(), "Token is empty!");

        return token;
    }
}
