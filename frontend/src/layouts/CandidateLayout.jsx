import {NavLink, Outlet, useNavigate} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import "../pages/Dashboard.css";

function CandidateLayout() {
    const {user, logout} = useAuth();
    const navigate = useNavigate();

    function handleLogout() {
        logout();
        navigate("/login", {replace: true});
    }

    return (
        <main className="dashboard-page">
            <header className="dashboard-header">
                <div>
                    <p className="dashboard-kicker">Candidate Portal</p>
                    <h1>Welcome, {user.firstName}</h1>
                </div>
                <button type="button" className="secondary-button" onClick={handleLogout}>Logout</button>
            </header>

            <nav className="dashboard-nav">
                <NavLink to="/candidate" end>Dashboard</NavLink>
                <NavLink to="/candidate/terms">Terms</NavLink>
                <NavLink to="/candidate/registrations/new">New Registration</NavLink>
                <NavLink to="/candidate/registrations" end>My Registrations</NavLink>
            </nav>

            <Outlet />
        </main>
    );
}

export default CandidateLayout;
