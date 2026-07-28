import apiClient from "../api/apiClient";

export async function getAdministrators() {
    const response = await apiClient.get("/administrators");
    return response.data;
}

export async function createAdministrator(administratorData) {
    const response = await apiClient.post("/administrators", administratorData);
    return response.data;
}
