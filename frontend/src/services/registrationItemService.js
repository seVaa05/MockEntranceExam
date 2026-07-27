import apiClient from "../api/apiClient";

export async function createRegistrationItem(registrationItemData) {
    const response = await apiClient.post("/registration-items", registrationItemData);
    return response.data;
}

export async function getRegistrationItems(registrationId) {
    const response = await apiClient.get(`/registration-items/registration/${registrationId}`);
    return response.data;
}
