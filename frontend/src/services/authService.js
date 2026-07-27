import apiClient from "../api/apiClient";

export async function login(credentials) {
    const response = await apiClient.post("/auth/login", credentials);
    return response.data;
}

export async function registerCandidate(candidateData) {
    const response = await apiClient.post("/candidates", candidateData);
    return response.data;
}
