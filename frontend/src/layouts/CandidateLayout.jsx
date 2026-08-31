import {NavLink, Outlet} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import {candidateNavItems} from "../utils/portalNavigation";
import "../pages/Dashboard.css";

function CandidateLayout() {
    const {user} = useAuth();

    return (
        <main className="dashboard-page">
            <header className="dashboard-header">
                <div>
                    <p className="dashboard-kicker">Candidate Portal</p>
                    <h1>Welcome, {user.firstName}</h1>
                </div>
            </header>

            <nav className="dashboard-nav">
                {candidateNavItems.map((item) => (
                    <NavLink key={item.to} to={item.to} end={item.end}>
                        {item.label}
                    </NavLink>
                ))}
            </nav>

            <Outlet />
        </main>
    );
}

export default CandidateLayout;
