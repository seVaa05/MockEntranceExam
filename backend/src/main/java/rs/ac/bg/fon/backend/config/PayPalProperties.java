package rs.ac.bg.fon.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.backend.exception.PayPalConfigurationException;

@Component
public class PayPalProperties {
    private final String clientId;
    private final String clientSecret;
    private final String mode;
    private final String baseUrl;
    private final String currency;
    private final String returnUrl;
    private final String cancelUrl;

    public PayPalProperties(
            @Value("${app.paypal.client-id:}") String clientId,
            @Value("${app.paypal.client-secret:}") String clientSecret,
            @Value("${app.paypal.mode:sandbox}") String mode,
            @Value("${app.paypal.base-url:https://api-m.sandbox.paypal.com}") String baseUrl,
            @Value("${app.paypal.currency:USD}") String currency,
            @Value("${app.paypal.return-url:http://localhost:5173/candidate/registrations?paypalReturn=true}") String returnUrl,
            @Value("${app.paypal.cancel-url:http://localhost:5173/candidate/registrations?paypalCancelled=true}") String cancelUrl
    ) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.mode = mode;
        this.baseUrl = baseUrl;
        this.currency = currency;
        this.returnUrl = returnUrl;
        this.cancelUrl = cancelUrl;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getMode() {
        return mode;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getCurrency() {
        return currency;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public String getCancelUrl() {
        return cancelUrl;
    }

    public void validateForSandboxPayment() {
        if (!"sandbox".equalsIgnoreCase(mode)) {
            throw new PayPalConfigurationException("Only PayPal Sandbox mode is allowed.");
        }

        if (isBlank(clientId) || isBlank(clientSecret)) {
            throw new PayPalConfigurationException("PAYPAL_CLIENT_ID and PAYPAL_CLIENT_SECRET are required.");
        }

        if (!baseUrl.contains("sandbox.paypal.com")) {
            throw new PayPalConfigurationException("PayPal base URL must point to Sandbox.");
        }

        if (isBlank(currency)) {
            throw new PayPalConfigurationException("PayPal currency is required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
