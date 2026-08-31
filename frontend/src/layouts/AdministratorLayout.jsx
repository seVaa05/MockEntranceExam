import {NavLink, Outlet} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import {administratorNavItems} from "../utils/portalNavigation";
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
                {administratorNavItems.map((item) => (
                    <NavLink key={item.to} to={item.to} end={item.end}>
                        {item.label}
                    </NavLink>
                ))}
            </nav>

            <Outlet />
        </main>
    );
}

export default AdministratorLayout;
