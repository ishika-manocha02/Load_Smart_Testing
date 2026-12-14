package api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import org.json.JSONObject;
import utils.TOTPGenerator;

public class TokenFetcher {

    private static final String BASE_URL = "https://shareindia86.utradesolutions.dev";
    private static final String DEVICE_ID = "4aa2d407a5d4495222d79300554f74d7";

    public static String getToken(String username, String password, String totpSecret) {
        try {

            // Step 1 — OTP Login
            JSONObject step1Body = new JSONObject();
            step1Body.put("identifier", username);
            step1Body.put("action", "generate");
            step1Body.put("is_phone", false);
            step1Body.put("platform", "web");

            Response step1Response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(step1Body.toString())
                .post("/api/accounts/v2/otp_login/");

            System.out.println("Step 1: " + step1Response.getBody().asString());

            if (step1Response.getStatusCode() != 200 &&
                step1Response.getStatusCode() != 201) {
                System.out.println("Step 1 FAILED for: " + username);
                return null;
            }

            // Step 2 — Login with password
            JSONObject step2Body = new JSONObject();
            step2Body.put("username", username);
            step2Body.put("password", password);
            step2Body.put("device_id", DEVICE_ID);
            step2Body.put("platform", "web");

            Response step2Response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(step2Body.toString())
                .post("/api/accounts/login/");

            System.out.println("Step 2: " + step2Response.getBody().asString());

            if (step2Response.getStatusCode() != 200 &&
                step2Response.getStatusCode() != 201) {
                System.out.println("Step 2 FAILED for: " + username);
                return null;
            }

            JSONObject step2Json = new JSONObject(step2Response.getBody().asString());
            String twoFactorToken = step2Json.getString("two_factor_token");
            System.out.println("Two Factor Token: " + twoFactorToken);

            // Step 3 — TOTP Verify
            String totp = TOTPGenerator.generateTOTP(totpSecret);
            System.out.println("Generated TOTP: " + totp);

            JSONObject step3Body = new JSONObject();
            step3Body.put("otp", totp);
            step3Body.put("token", twoFactorToken);
            step3Body.put("username", username);
            step3Body.put("platform", "web");
            step3Body.put("device_id", DEVICE_ID);
            step3Body.put("totp_enable", true);
            step3Body.put("is_forget_totp", false);

            Response step3Response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(step3Body.toString())
                .post("/api/accounts/v2/otp_verify/");

            System.out.println("Step 3: " + step3Response.getBody().asString());

            JSONObject step3Json = new JSONObject(step3Response.getBody().asString());

            if (step3Json.has("access_token")) {
                String accessToken = step3Json.getString("access_token");
                System.out.println("Token: " + accessToken);
                return accessToken;
            } else {
                System.out.println("Token FAILED for: " + username);
                return null;
            }

        } catch (Exception e) {
            System.out.println("Error for " + username + ": " + e.getMessage());
            return null;
        }
    }
}