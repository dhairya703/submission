package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class ChallengeRunner implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void run(String... args) throws Exception {
        System.out.println("ChallengeRunner started");

        // Step 1: Generate access token and webhook URL
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        UserDetailsRequest userDetails = new UserDetailsRequest(
            "Dhairya Garg",
            "22BPS1050",
            "Dhairyagarg06@gmail.com"
        );

        try {
            // Use Map to capture JSON response
            ResponseEntity<Map> responseEntity = restTemplate.postForEntity(
                generateWebhookUrl,
                userDetails,
                Map.class
            );

            System.out.println("----------- SERVER RESPONSE -----------");
            System.out.println(responseEntity.getBody());
            System.out.println("---------------------------------------");
            System.out.println("HTTP Status Code: " + responseEntity.getStatusCode());

            if (responseEntity.getBody() == null) {
                System.err.println("No response body received.");
                return;
            }

            // Extract webhook URL and access token (correct keys)
            Map body = responseEntity.getBody();
            String webhookUrl = (String) body.get("webhook");           // key is "webhook"
            String accessToken = (String) body.get("accessToken");      // key is "accessToken"

            if (webhookUrl == null || accessToken == null) {
                System.err.println("Webhook URL or Access Token missing in response.");
                return;
            }

            // Step 2: Post SQL query
            Map<String, String> sqlBody = new HashMap<>();
            sqlBody.put("finalQuery", "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e1.DOB < e2.DOB GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME ORDER BY e1.EMP_ID DESC;");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
                        System.out.println(accessToken);


            HttpEntity<Map<String, String>> sqlRequest = new HttpEntity<>(sqlBody, headers);

            ResponseEntity<String> sqlResponse = restTemplate.postForEntity(webhookUrl, sqlRequest, String.class);

            System.out.println("----------- SQL SUBMISSION RESPONSE -----------");
            System.out.println(sqlResponse.getBody());
            System.out.println("-----------------------------------------------");

        } catch (Exception e) {
            System.err.println("An error occurred while calling the API: " + e.getMessage());
        }
    }
}
