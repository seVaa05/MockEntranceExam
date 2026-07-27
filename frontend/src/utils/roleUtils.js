export function normalizeRole(role) {
    return role?.toLowerCase() || "";
}

export function getHomePathForRole(role) {
    const normalizedRole = normalizeRole(role);

    if (normalizedRole === "candidate") {
        return "/candidate";
    }

    if (normalizedRole === "administrator") {
        return "/admin";
    }

    return "/login";
}
