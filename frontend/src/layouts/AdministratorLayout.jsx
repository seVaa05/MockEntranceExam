import {NavLink, Outlet} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import "../pages/Dashboard.css";

function AdministratorLayout() {
    const {user} = useAuth();

    return (
        <main className="dashboard-page admin-page">
            <header className="dashboard-header admin-header">
                <div>
                    <p className="dashboard-kicker">Administrator Portal</p>
                    <h1>Welcome, {user.firstName}</h1>
                </div>
            </header>

            <nav className="dashboard-nav admin-nav">
                <NavLink to="/admin" end>Dashboard</NavLink>
                <NavLink to="/admin/terms">Terms</NavLink>
                <NavLink to="/admin/registrations">Registrations</NavLink>
                <NavLink to="/admin/payments">Payments</NavLink>
                <NavLink to="/admin/statistics">Statistics</NavLink>
                <NavLink to="/admin/administrators/new">New Administrator</NavLink>
            </nav>

            <Outlet />
        </main>
    );
}

export default AdministratorLayout;
