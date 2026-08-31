package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import rs.ac.bg.fon.backend.config.PayPalProperties;
import rs.ac.bg.fon.backend.dto.PayPalOrderResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PayPalRestClientTest {

    private PayPalRestClient payPalRestClient;

    @BeforeEach
    void setUp() {
        PayPalProperties payPalProperties = new PayPalProperties(
                "client-id",
                "client-secret",
                "sandbox",
                "https://api-m.sandbox.paypal.com",
                "USD",
                "http://localhost:5173/candidate/registrations?paypalReturn=true",
                "http://localhost:5173/candidate/registrations?paypalCancelled=true"
        );
        payPalRestClient = new PayPalRestClient(RestClient.builder(), payPalProperties);
    }

    @Test
    void parseOrderResultUsesPayerActionApprovalUrl() {
        PayPalOrderResult result = payPalRestClient.parseOrderResult("""
                {
                  "id": "ORDER-1",
                  "status": "PAYER_ACTION_REQUIRED",
                  "links": [
                    {
                      "href": "https://www.sandbox.paypal.com/checkoutnow?token=ORDER-1",
                      "rel": "payer-action",
                      "method": "GET"
                    }
                  ]
                }
                """);

        assertEquals("ORDER-1", result.getOrderId());
        assertEquals("https://www.sandbox.paypal.com/checkoutnow?token=ORDER-1", result.getApprovalUrl());
    }

    @Test
    void parseOrderResultFallsBackToApproveApprovalUrl() {
        PayPalOrderResult result = payPalRestClient.parseOrderResult("""
                {
                  "id": "ORDER-1",
                  "status": "CREATED",
                  "links": [
                    {
                      "href": "https://www.sandbox.paypal.com/checkoutnow?token=ORDER-1",
                      "rel": "approve",
                      "method": "GET"
                    }
                  ]
                }
                """);

        assertEquals("https://www.sandbox.paypal.com/checkoutnow?token=ORDER-1", result.getApprovalUrl());
    }

    @Test
    void parseOrderResultPrefersPayerActionOverApprove() {
        PayPalOrderResult result = payPalRestClient.parseOrderResult("""
                {
                  "id": "ORDER-1",
                  "status": "PAYER_ACTION_REQUIRED",
                  "links": [
                    {
                      "href": "https://www.sandbox.paypal.com/checkoutnow?token=APPROVE",
                      "rel": "approve",
                      "method": "GET"
                    },
                    {
                      "href": "https://www.sandbox.paypal.com/checkoutnow?token=PAYER-ACTION",
                      "rel": "payer-action",
                      "method": "GET"
                    }
                  ]
                }
                """);

        assertEquals("https://www.sandbox.paypal.com/checkoutnow?token=PAYER-ACTION", result.getApprovalUrl());
    }

    @Test
    void parseOrderResultReturnsNullWhenApprovalLinkIsMissing() {
        PayPalOrderResult result = payPalRestClient.parseOrderResult("""
                {
                  "id": "ORDER-1",
                  "status": "CREATED",
                  "links": [
                    {
                      "href": "https://api-m.sandbox.paypal.com/v2/checkout/orders/ORDER-1",
                      "rel": "self",
                      "method": "GET"
                    }
                  ]
                }
                """);

        assertNull(result.getApprovalUrl());
    }

    @Test
    void parseOrderResultReturnsNullWhenLinksIsNotArray() {
        PayPalOrderResult result = payPalRestClient.parseOrderResult("""
                {
                  "id": "ORDER-1",
                  "status": "CREATED",
                  "links": {
                    "href": "https://www.sandbox.paypal.com/checkoutnow?token=ORDER-1",
                    "rel": "payer-action"
                  }
                }
                """);

        assertNull(result.getApprovalUrl());
    }

    @Test
    void parseOrderResultIgnoresApprovalLinksWithoutValidHref() {
        PayPalOrderResult result = payPalRestClient.parseOrderResult("""
                {
                  "id": "ORDER-1",
                  "status": "CREATED",
                  "links": [
                    {
                      "rel": "payer-action",
                      "method": "GET"
                    },
                    {
                      "href": "   ",
                      "rel": "approve",
                      "method": "GET"
                    }
                  ]
                }
                """);

        assertNull(result.getApprovalUrl());
    }
}
