import {NavLink, Outlet, useNavigate} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import "../pages/Dashboard.css";

function AdministratorLayout() {
    const {user, logout} = useAuth();
    const navigate = useNavigate();

    function handleLogout() {
        logout();
        navigate("/login", {replace: true});
    }

    return (
        <main className="dashboard-page">
            <header className="dashboard-header admin-header">
                <div>
                    <p className="dashboard-kicker">Administrator Portal</p>
                    <h1>Welcome, {user.firstName}</h1>
                </div>
                <button type="button" className="secondary-button" onClick={handleLogout}>Logout</button>
            </header>

            <nav className="dashboard-nav admin-nav">
                <NavLink to="/admin" end>Dashboard</NavLink>
                <NavLink to="/admin/terms">Terms</NavLink>
                <NavLink to="/admin/prices">Prices</NavLink>
                <NavLink to="/admin/registrations">Registrations</NavLink>
                <NavLink to="/admin/payments">Payments</NavLink>
            </nav>

            <Outlet />
        </main>
    );
}

export default AdministratorLayout;
