package com.example.claims;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:claims-api-test",
                "app.kafka.enabled=false",
                "CLAIMANT_PASSWORD=claimant-demo",
                "OFFICER_PASSWORD=officer-demo"
        }
)
class ClaimApiTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private JsonMapper jsonMapper;

    private final HttpClient client = HttpClient.newHttpClient();

    private static final String CLAIMANT =
            "claimant@example.com:claimant-demo";

    private static final String CLAIMANT_TWO =
            "claimant2@example.com:claimant-demo";

    private static final String OFFICER =
            "officer@example.com:officer-demo";

    // ==================================================
    // TEST 1: AUTHENTICATION AND AUTHORISATION
    // ==================================================

    @Test
    void shouldEnforceAuthenticationAndRoles()
            throws Exception {

        assertEquals(
                401,
                send(
                        "GET",
                        "/api/claims/my",
                        null,
                        null
                ).statusCode()
        );

        assertEquals(
                403,
                send(
                        "GET",
                        "/api/staff/claims",
                        CLAIMANT,
                        null
                ).statusCode()
        );

        assertEquals(
                200,
                send(
                        "GET",
                        "/api/staff/claims",
                        OFFICER,
                        null
                ).statusCode()
        );
    }

    // ==================================================
    // TEST 2: REQUEST VALIDATION
    // ==================================================

    @Test
    void shouldRejectNegativeClaimAmount()
            throws Exception {

        HttpResponse<String> response = send(
                "POST",
                "/api/claims",
                CLAIMANT,
                claimBody(-1000)
        );

        assertEquals(400, response.statusCode());
    }

    // ==================================================
    // TEST 3: CLAIM OWNERSHIP
    // ==================================================

    @Test
    void shouldPreventAccessToAnotherClaimantsClaim()
            throws Exception {

        String claimId = createClaim();

        HttpResponse<String> response = send(
                "GET",
                "/api/claims/" + claimId,
                CLAIMANT_TWO,
                null
        );

        assertEquals(404, response.statusCode());
    }

    // ==================================================
    // TEST 4: COMPLETE CLAIM LIFECYCLE
    // ==================================================

    @Test
    void shouldCompleteClaimLifecycle()
            throws Exception {

        String claimId = createClaim();

        String staffPath = "/api/staff/claims/" + claimId;

        // Assign claim.
        HttpResponse<String> assigned = send(
                "POST",
                staffPath + "/assign",
                OFFICER,
                null
        );

        assertEquals(200, assigned.statusCode());

        assertEquals(
                "UNDER_REVIEW",
                jsonMapper.readTree(assigned.body())
                        .get("status").asText()
        );

        // Prevent settlement before approval.
        assertEquals(
                409,
                send(
                        "POST",
                        staffPath + "/settle",
                        OFFICER,
                        null
                ).statusCode()
        );

        // Prevent approval exceeding claimed amount.
        assertEquals(
                400,
                send(
                        "POST",
                        staffPath + "/approve",
                        OFFICER,
                        """
                        {
                            "approvedAmount": 6000
                        }
                        """
                ).statusCode()
        );

        // Request additional information.
        HttpResponse<String> informationRequest = send(
                "POST",
                staffPath + "/information-requests",
                OFFICER,
                """
                {
                    "text": "Provide accident report reference"
                }
                """
        );

        assertEquals(
                200,
                informationRequest.statusCode()
        );

        String requestId = jsonMapper
                .readTree(informationRequest.body())
                .get("id").asText();

        // Respond to information request.
        assertEquals(
                200,
                send(
                        "POST",
                        "/api/claims/" + claimId +
                                "/information-requests/" +
                                requestId + "/respond",
                        CLAIMANT,
                        """
                        {
                            "text": "POL-12345"
                        }
                        """
                ).statusCode()
        );

        // Approve the claim.
        HttpResponse<String> approved = send(
                "POST",
                staffPath + "/approve",
                OFFICER,
                """
                {
                    "approvedAmount": 4500
                }
                """
        );

        assertEquals(200, approved.statusCode());

        assertEquals(
                "APPROVED",
                jsonMapper.readTree(approved.body())
                        .get("status").asText()
        );

        // Settle the claim.
        HttpResponse<String> settled = send(
                "POST",
                staffPath + "/settle",
                OFFICER,
                null
        );

        assertEquals(200, settled.statusCode());

        assertEquals(
                "SETTLED",
                jsonMapper.readTree(settled.body())
                        .get("status").asText()
        );

        // Verify the audit trail.
        HttpResponse<String> history = send(
                "GET",
                "/api/claims/" + claimId + "/history",
                CLAIMANT,
                null
        );

        assertEquals(200, history.statusCode());

        assertEquals(
                6,
                jsonMapper.readTree(history.body()).size()
        );

        // Verify that the staff dashboard loads.
        assertEquals(
                200,
                send(
                        "GET",
                        "/api/staff/dashboard/summary",
                        OFFICER,
                        null
                ).statusCode()
        );
    }

    // ==================================================
    // TEST HELPERS
    // ==================================================

    private String createClaim() throws Exception {

        HttpResponse<String> response = send(
                "POST",
                "/api/claims",
                CLAIMANT,
                claimBody(5000)
        );

        assertEquals(201, response.statusCode());

        return jsonMapper.readTree(response.body())
                .get("id").asText();
    }

    private String claimBody(int amount) {

        return """
                {
                    "type": "MOTOR",
                    "incidentDate": "%s",
                    "description": "Automated integration test",
                    "market": "MY",
                    "currency": "MYR",
                    "claimedAmount": %d
                }
                """.formatted(
                        LocalDate.now().minusDays(1),
                        amount
                );
    }

    private HttpResponse<String> send(
            String method,
            String path,
            String credentials,
            String body
    ) throws Exception {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(URI.create(
                                "http://localhost:" + port + path
                        ));

        if (credentials != null) {

            String encoded = Base64.getEncoder()
                    .encodeToString(
                            credentials.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            builder.header(
                    "Authorization",
                    "Basic " + encoded
            );
        }

        if (body != null) {

            builder.header(
                    "Content-Type",
                    "application/json"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(body)
            );

        } else {

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.noBody()
            );
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }
}