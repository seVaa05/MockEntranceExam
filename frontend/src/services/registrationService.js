import apiClient from "../api/apiClient";

export async function getMyRegistrations() {
    const response = await apiClient.get("/registrations/my");
    return response.data;
}

export async function getRegistrations() {
    const response = await apiClient.get("/registrations");
    return response.data;
}

export async function createRegistration(registrationData) {
    const response = await apiClient.post("/registrations", registrationData);
    return response.data;
}

export async function createRegistrationWithItems(registrationData) {
    const response = await apiClient.post("/registrations/with-items", registrationData);
    return response.data;
}

export async function approveRegistration(registrationId) {
    const response = await apiClient.post(`/registrations/${registrationId}/approve`);
    return response.data;
}

export async function updateRegistration(registrationId, registrationData) {
    const response = await apiClient.put(`/registrations/${registrationId}`, registrationData);
    return response.data;
}

export async function cancelRegistration(registrationId) {
    await apiClient.delete(`/registrations/${registrationId}`);
}
