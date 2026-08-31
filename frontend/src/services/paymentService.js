import apiClient from "../api/apiClient";

export async function getPayments() {
    const response = await apiClient.get("/payments");
    return response.data;
}

export async function createPayment(paymentData) {
    const response = await apiClient.post("/payments", paymentData);
    return response.data;
}

export async function simulateSuccessfulPayment(registrationId) {
    const response = await apiClient.post(`/payments/${registrationId}/simulate-success`);
    return response.data;
}

export async function createPayPalOrder(registrationId) {
    const response = await apiClient.post("/payments/paypal/create-order", {registrationId});
    return response.data;
}

export async function capturePayPalOrder(orderId) {
    const response = await apiClient.post(`/payments/paypal/${orderId}/capture`);
    return response.data;
}

export async function updatePayment(paymentId, paymentData) {
    const response = await apiClient.put(`/payments/${paymentId}`, paymentData);
    return response.data;
}

export async function deletePayment(paymentId) {
    await apiClient.delete(`/payments/${paymentId}`);
}
