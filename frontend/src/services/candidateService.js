import apiClient from "../api/apiClient";

export async function getCandidates() {
    const response = await apiClient.get("/candidates");
    return response.data;
}
