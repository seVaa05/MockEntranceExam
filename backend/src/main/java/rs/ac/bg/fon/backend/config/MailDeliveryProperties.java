package rs.ac.bg.fon.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.backend.exception.MailConfigurationException;

@Component
public class MailDeliveryProperties {
    private final String from;
    private final boolean testMode;
    private final String testRecipient;

    public MailDeliveryProperties(
            @Value("${app.mail.from}") String from,
            @Value("${app.mail.test-mode:true}") boolean testMode,
            @Value("${app.mail.test-recipient:}") String testRecipient
    ) {
        this.from = from;
        this.testMode = testMode;
        this.testRecipient = testRecipient;
    }

    public String getFrom() {
        return from;
    }

    public boolean isTestMode() {
        return testMode;
    }

    public String resolveActualRecipient(String logicalRecipient) {
        if (isBlank(logicalRecipient)) {
            throw new MailConfigurationException("Mail recipient is required.");
        }

        if (!testMode) {
            return logicalRecipient;
        }

        if (isBlank(testRecipient)) {
            throw new MailConfigurationException("app.mail.test-recipient is required when app.mail.test-mode=true.");
        }

        return testRecipient;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
