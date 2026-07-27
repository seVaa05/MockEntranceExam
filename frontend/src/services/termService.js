import apiClient from "../api/apiClient";

export async function getTerms() {
    const response = await apiClient.get("/terms");
    return response.data;
}

export async function createTerm(termData) {
    const response = await apiClient.post("/terms", termData);
    return response.data;
}

export async function updateTerm(termId, termData) {
    const response = await apiClient.put(`/terms/${termId}`, termData);
    return response.data;
}

export async function deleteTerm(termId) {
    await apiClient.delete(`/terms/${termId}`);
}
