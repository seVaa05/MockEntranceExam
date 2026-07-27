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
        isAuthenticated: Boolean(user),
    }), [user]);

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
}
