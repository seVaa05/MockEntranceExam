import {Navigate, useLocation} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import {getHomePathForRole, normalizeRole} from "../utils/roleUtils";

function ProtectedRoute({allowedRoles, children}) {
    const {user, isAuthenticated} = useAuth();
    const location = useLocation();

    if (!isAuthenticated) {
        return <Navigate to="/login" state={{from: location}} replace />;
    }

    const currentRole = normalizeRole(user.role);

    if (allowedRoles && !allowedRoles.includes(currentRole)) {
        return <Navigate to={getHomePathForRole(user.role)} replace />;
    }

    return children;
}

export default ProtectedRoute;
