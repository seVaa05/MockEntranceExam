import {useMemo, useState} from "react";
import {login as loginRequest} from "../services/authService";
import AuthContext from "./authContext";

function getStoredUser() {
    const storedUser = localStorage.getItem("user");
    return storedUser ? JSON.parse(storedUser) : null;
}

export function AuthProvider({children}) {
    const [user, setUser] = useState(getStoredUser);

    async function login(credentials) {
        const loggedUser = await loginRequest(credentials);

        localStorage.setItem("accessToken", loggedUser.token);
        localStorage.setItem("token", loggedUser.token);
        localStorage.setItem("user", JSON.stringify(loggedUser));
        setUser(loggedUser);

        return loggedUser;
    }

    // accept a login response object and set auth state (used after exchange)
    function setAuthFromResponse(loginResponse) {
        if (!loginResponse) return;
        localStorage.setItem("accessToken", loginResponse.token);
        localStorage.setItem("token", loginResponse.token);
        localStorage.setItem("user", JSON.stringify(loginResponse));
        setUser(loginResponse);
    }

    function logout() {
        localStorage.removeItem("accessToken");
        localStorage.removeItem("token");
        localStorage.removeItem("user");
        setUser(null);
    }

    const value = useMemo(() => ({
        user,
        login,
        logout,
        setAuthFromResponse,
        isAuthenticated: Boolean(user),
    }), [user]);

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
}
