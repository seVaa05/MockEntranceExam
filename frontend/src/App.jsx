import {useEffect, useState} from "react";
import AppRoutes from "./routes/AppRoutes.jsx";
import {useAuth} from "./context/useAuth.js";
import {Link, useNavigate} from "react-router-dom";
import {getHomePathForRole, normalizeRole} from "./utils/roleUtils.js";
import LogoutConfirmationDialog from "./components/LogoutConfirmationDialog.jsx";
import PortalMobileNavigation from "./components/PortalMobileNavigation.jsx";
import './App.css'

function App(){
  const {user, logout} = useAuth();
  const navigate = useNavigate();
  const [showScrollTop, setShowScrollTop] = useState(false);
  const [isLogoutDialogOpen, setIsLogoutDialogOpen] = useState(false);
  const roleClass = user?.role ? `app-shell-${user.role.toLowerCase()}` : "";
  const normalizedRole = user ? normalizeRole(user.role) : "";
  const homePath = user ? getHomePathForRole(user.role) : "/login";

  useEffect(() => {
    function updateScrollTopVisibility() {
      setShowScrollTop(window.scrollY > 0);
    }

    updateScrollTopVisibility();
    window.addEventListener("scroll", updateScrollTopVisibility, {passive: true});

    return () => {
      window.removeEventListener("scroll", updateScrollTopVisibility);
    };
  }, []);

  function handleLogout() {
    logout();
    setIsLogoutDialogOpen(false);
    navigate("/login", {replace: true});
  }

  function scrollToTop() {
    window.scrollTo({top: 0, behavior: "smooth"});
  }

  return (
    <div className={`app-shell ${roleClass}`}>
      <header className="app-header">
        <div className="app-header-inner">
          <Link className="app-brand" to={homePath} aria-label="Go to dashboard">
            <img src="/njt-logo.png" alt="" />
          </Link>
          {(normalizedRole === "candidate" || normalizedRole === "administrator") && (
            <PortalMobileNavigation role={normalizedRole} />
          )}
          {user && (
            <button
              type="button"
              className="app-logout-button"
              onClick={() => setIsLogoutDialogOpen(true)}
              aria-label="Logout"
            >
              <svg aria-hidden="true" viewBox="0 0 24 24" focusable="false">
                <path d="M12 2.25a1.25 1.25 0 0 1 1.25 1.25v8a1.25 1.25 0 1 1-2.5 0v-8A1.25 1.25 0 0 1 12 2.25Z" />
                <path d="M7.58 5.44a1.25 1.25 0 0 1-.16 1.76 7.25 7.25 0 1 0 9.16 0 1.25 1.25 0 1 1 1.6-1.92 9.75 9.75 0 1 1-12.36 0 1.25 1.25 0 0 1 1.76.16Z" />
              </svg>
            </button>
          )}
        </div>
      </header>

      <div className="app-content">
        <AppRoutes />
      </div>

      <footer className="app-footer">
        <div className="app-footer-inner">
          <span>Profiles</span>
          <nav aria-label="Profile links">
            <a href="https://github.com/seVaa05" target="_blank" rel="noreferrer" aria-label="GitHub profile">
              <svg aria-hidden="true" viewBox="0 0 24 24" focusable="false">
                <path d="M12 2C6.48 2 2 6.58 2 12.24c0 4.52 2.87 8.35 6.85 9.7.5.1.68-.22.68-.49v-1.72c-2.79.62-3.38-1.38-3.38-1.38-.45-1.19-1.11-1.51-1.11-1.51-.91-.64.07-.63.07-.63 1.01.07 1.54 1.06 1.54 1.06.89 1.57 2.34 1.12 2.91.85.09-.66.35-1.12.64-1.37-2.23-.26-4.57-1.14-4.57-5.06 0-1.12.39-2.03 1.03-2.75-.1-.26-.45-1.3.1-2.71 0 0 .84-.27 2.75 1.05A9.39 9.39 0 0 1 12 6.93c.85 0 1.71.12 2.51.35 1.91-1.32 2.75-1.05 2.75-1.05.55 1.41.2 2.45.1 2.71.64.72 1.03 1.63 1.03 2.75 0 3.93-2.35 4.8-4.59 5.05.36.32.68.94.68 1.9v2.81c0 .27.18.59.69.49A10.2 10.2 0 0 0 22 12.24C22 6.58 17.52 2 12 2Z" />
              </svg>
            </a>
            <a href="https://www.linkedin.com/in/lazar-sević-1b6681329" target="_blank" rel="noreferrer" aria-label="LinkedIn profile">
              <svg aria-hidden="true" viewBox="0 0 24 24" focusable="false">
                <path d="M6.94 8.98H3.56V20h3.38V8.98ZM7.16 5.57C7.16 4.52 6.36 3.75 5.25 3.75s-1.91.77-1.91 1.82c0 1.02.78 1.82 1.87 1.82h.02c1.13 0 1.93-.8 1.93-1.82ZM20.66 13.68c0-3.38-1.8-4.95-4.2-4.95-1.94 0-2.8 1.07-3.28 1.82V8.98H9.81c.04 1.03 0 11.02 0 11.02h3.37v-6.15c0-.33.02-.66.12-.89.26-.66.86-1.35 1.86-1.35 1.31 0 1.84 1.02 1.84 2.52V20h3.37l.29-6.32Z" />
              </svg>
            </a>
          </nav>
        </div>
      </footer>

      <button
        type="button"
        className={`scroll-top-button ${showScrollTop ? "scroll-top-button-visible" : ""}`}
        onClick={scrollToTop}
        aria-label="Back to top"
        aria-hidden={!showScrollTop}
        tabIndex={showScrollTop ? 0 : -1}
      >
        <svg aria-hidden="true" viewBox="0 0 24 24" focusable="false">
          <path d="M12 5.5a1 1 0 0 1 .7.29l6 6a1 1 0 1 1-1.4 1.42L13 8.91V18a1 1 0 1 1-2 0V8.91l-4.3 4.3a1 1 0 0 1-1.4-1.42l6-6a1 1 0 0 1 .7-.29Z" />
        </svg>
      </button>

      <LogoutConfirmationDialog
        isOpen={isLogoutDialogOpen}
        onCancel={() => setIsLogoutDialogOpen(false)}
        onConfirm={handleLogout}
      />
    </div>
  );
}

export default App;
