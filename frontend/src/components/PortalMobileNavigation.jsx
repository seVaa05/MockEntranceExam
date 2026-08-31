import {useEffect, useRef, useState} from "react";
import {NavLink, useLocation, useNavigate} from "react-router-dom";
import {useAuth} from "../context/useAuth";
import {administratorNavItems, candidateNavItems} from "../utils/portalNavigation";
import LogoutConfirmationDialog from "./LogoutConfirmationDialog";

const navItemsByRole = {
    administrator: administratorNavItems,
    candidate: candidateNavItems,
};

function PortalMobileNavigation({role}) {
    const {logout} = useAuth();
    const navigate = useNavigate();
    const location = useLocation();
    const menuRef = useRef(null);
    const [menuState, setMenuState] = useState({isOpen: false, pathname: location.pathname});
    const [isLogoutDialogOpen, setIsLogoutDialogOpen] = useState(false);
    const navItems = navItemsByRole[role] || [];
    const mobileMenuId = `${role}-mobile-navigation`;
    const isMenuOpen = menuState.isOpen && menuState.pathname === location.pathname;

    useEffect(() => {
        if (!isMenuOpen) {
            return undefined;
        }

        function closeMenu() {
            setMenuState((currentState) => ({...currentState, isOpen: false}));
        }

        function handleKeyDown(event) {
            if (event.key === "Escape") {
                closeMenu();
            }
        }

        function handlePointerDown(event) {
            if (menuRef.current && !menuRef.current.contains(event.target)) {
                closeMenu();
            }
        }

        document.addEventListener("keydown", handleKeyDown);
        document.addEventListener("pointerdown", handlePointerDown);

        return () => {
            document.removeEventListener("keydown", handleKeyDown);
            document.removeEventListener("pointerdown", handlePointerDown);
        };
    }, [isMenuOpen]);

    function closeMenu() {
        setMenuState((currentState) => ({...currentState, isOpen: false}));
    }

    function handleConfirmLogout() {
        logout();
        setIsLogoutDialogOpen(false);
        closeMenu();
        navigate("/login", {replace: true});
    }

    function openLogoutDialog() {
        closeMenu();
        setIsLogoutDialogOpen(true);
    }

    if (!navItems.length) {
        return null;
    }

    return (
        <div className="portal-mobile-nav" ref={menuRef}>
            <button
                type="button"
                className="portal-menu-toggle"
                onClick={() => setMenuState((currentState) => ({
                    isOpen: currentState.pathname === location.pathname ? !currentState.isOpen : true,
                    pathname: location.pathname,
                }))}
                aria-label="Toggle navigation"
                aria-expanded={isMenuOpen}
                aria-controls={mobileMenuId}
            >
                <span aria-hidden="true">☰</span>
            </button>

            <nav
                className={`portal-mobile-menu ${isMenuOpen ? "portal-mobile-menu-open" : ""}`}
                id={mobileMenuId}
                aria-label={`${role} navigation`}
            >
                {navItems.map((item) => (
                    <NavLink key={item.to} to={item.to} end={item.end} onClick={closeMenu}>
                        {item.label}
                    </NavLink>
                ))}

                <button type="button" className="portal-mobile-logout" onClick={openLogoutDialog}>
                    Logout
                </button>
            </nav>

            <LogoutConfirmationDialog
                isOpen={isLogoutDialogOpen}
                onCancel={() => setIsLogoutDialogOpen(false)}
                onConfirm={handleConfirmLogout}
            />
        </div>
    );
}

export default PortalMobileNavigation;
