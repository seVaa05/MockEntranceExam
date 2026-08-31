package rs.ac.bg.fon.backend.services.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import rs.ac.bg.fon.backend.config.PayPalProperties;
import rs.ac.bg.fon.backend.dto.PayPalOrderResult;
import rs.ac.bg.fon.backend.exception.PayPalApiException;
import rs.ac.bg.fon.backend.services.PayPalClient;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PayPalRestClient implements PayPalClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final PayPalProperties payPalProperties;

    public PayPalRestClient(RestClient.Builder restClientBuilder, PayPalProperties payPalProperties) {
        this.restClient = restClientBuilder.baseUrl(payPalProperties.getBaseUrl()).build();
        this.objectMapper = new ObjectMapper();
        this.payPalProperties = payPalProperties;
    }

    @Override
    public PayPalOrderResult createOrder(Long registrationId, BigDecimal amount, String currency) {
        payPalProperties.validateForSandboxPayment();

        Map<String, Object> payload = Map.of(
                "intent", "CAPTURE",
                "purchase_units", List.of(Map.of(
                        "reference_id", String.valueOf(registrationId),
                        "description", "Mock Entrance Exam registration #" + registrationId,
                        "amount", Map.of(
                                "currency_code", currency,
                                "value", amount.toPlainString()
                        )
                )),
                "payment_source", Map.of(
                        "paypal", Map.of(
                                "experience_context", Map.of(
                                        "payment_method_preference", "IMMEDIATE_PAYMENT_REQUIRED",
                                        "brand_name", "Mock Entrance Exam",
                                        "landing_page", "LOGIN",
                                        "shipping_preference", "NO_SHIPPING",
                                        "user_action", "PAY_NOW",
                                        "return_url", payPalProperties.getReturnUrl(),
                                        "cancel_url", payPalProperties.getCancelUrl()
                                )
                        )
                )
        );

        try {
            String response = restClient.post()
                    .uri("/v2/checkout/orders")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + requestAccessToken())
                    .header("PayPal-Request-Id", UUID.randomUUID().toString())
                    .header("Prefer", "return=representation")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            return parseOrderResult(response);
        } catch (RestClientException exception) {
            throw new PayPalApiException("PayPal create order request failed.", exception);
        }
    }

    @Override
    public PayPalOrderResult captureOrder(String orderId) {
        payPalProperties.validateForSandboxPayment();

        try {
            String response = restClient.post()
                    .uri("/v2/checkout/orders/{orderId}/capture", orderId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + requestAccessToken())
                    .header("PayPal-Request-Id", UUID.randomUUID().toString())
                    .header("Prefer", "return=representation")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of())
                    .retrieve()
                    .body(String.class);

            return parseOrderResult(response);
        } catch (RestClientException exception) {
            throw new PayPalApiException("PayPal capture order request failed.", exception);
        }
    }

    private String requestAccessToken() {
        String credentials = payPalProperties.getClientId() + ":" + payPalProperties.getClientSecret();
        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        try {
            String response = restClient.post()
                    .uri("/v1/oauth2/token")
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + encodedCredentials)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body("grant_type=client_credentials")
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            String accessToken = textValue(json, "access_token");
            if (accessToken == null || accessToken.isBlank()) {
                throw new PayPalApiException("PayPal access token response did not contain an access token.");
            }
            return accessToken;
        } catch (JsonProcessingException | RestClientException exception) {
            throw new PayPalApiException("PayPal access token request failed.", exception);
        }
    }

    PayPalOrderResult parseOrderResult(String response) {
        try {
            JsonNode json = objectMapper.readTree(response);
            JsonNode capture = firstCapture(json);
            JsonNode captureAmount = capture == null ? null : capture.path("amount");

            return new PayPalOrderResult(
                    textValue(json, "id"),
                    textValue(json, "status"),
                    approvalUrl(json),
                    textValue(capture, "id"),
                    textValue(capture, "status"),
                    decimalValue(captureAmount, "value"),
                    textValue(captureAmount, "currency_code")
            );
        } catch (JsonProcessingException exception) {
            throw new PayPalApiException("PayPal response could not be parsed.", exception);
        }
    }

    private String approvalUrl(JsonNode json) {
        JsonNode links = json.path("links");
        if (!links.isArray()) {
            return null;
        }

        String fallbackApproveUrl = null;

        for (JsonNode link : links) {
            String rel = textValue(link, "rel");
            String href = textValue(link, "href");

            if (href == null || href.isBlank()) {
                continue;
            }

            if ("payer-action".equalsIgnoreCase(rel)) {
                return href;
            }

            if ("approve".equalsIgnoreCase(rel)) {
                fallbackApproveUrl = href;
            }
        }

        return fallbackApproveUrl;
    }

    private JsonNode firstCapture(JsonNode json) {
        JsonNode purchaseUnits = json.path("purchase_units");
        if (!purchaseUnits.isArray() || purchaseUnits.isEmpty()) {
            return null;
        }

        JsonNode captures = purchaseUnits.get(0).path("payments").path("captures");
        if (!captures.isArray() || captures.isEmpty()) {
            return null;
        }

        return captures.get(0);
    }

    private String textValue(JsonNode json, String fieldName) {
        if (json == null || !json.hasNonNull(fieldName)) {
            return null;
        }
        return json.get(fieldName).asText();
    }

    private BigDecimal decimalValue(JsonNode json, String fieldName) {
        String value = textValue(json, fieldName);
        return value == null ? null : new BigDecimal(value);
    }
}
