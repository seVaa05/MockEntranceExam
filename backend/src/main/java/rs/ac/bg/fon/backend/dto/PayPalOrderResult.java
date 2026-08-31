package rs.ac.bg.fon.backend.dto;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class PayPalOrderResult {
    private final String orderId;
    private final String status;
    private final String approvalUrl;
    private final String captureId;
    private final String captureStatus;
    private final BigDecimal capturedAmount;
    private final String capturedCurrency;

    public PayPalOrderResult(String orderId, String status, String approvalUrl, String captureId,
                             String captureStatus, BigDecimal capturedAmount, String capturedCurrency) {
        this.orderId = orderId;
        this.status = status;
        this.approvalUrl = approvalUrl;
        this.captureId = captureId;
        this.captureStatus = captureStatus;
        this.capturedAmount = capturedAmount;
        this.capturedCurrency = capturedCurrency;
    }

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status)
                && (captureStatus == null || "COMPLETED".equalsIgnoreCase(captureStatus));
    }
}
