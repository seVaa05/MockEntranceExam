import {Navigate, Route, Routes} from "react-router-dom";
import LoginPage from "../pages/auth/LoginPage.jsx";
import RegisterPage from "../pages/auth/RegisterPage.jsx";
import CandidateLayout from "../layouts/CandidateLayout.jsx";
import AdministratorLayout from "../layouts/AdministratorLayout.jsx";
import ProtectedRoute from "./ProtectedRoute.jsx";
import CandidateDashboard from "../pages/candidate/CandidateDashboard.jsx";
import AvailableTermsPage from "../pages/candidate/AvailableTermsPage.jsx";
import CreateRegistrationPage from "../pages/candidate/CreateRegistrationPage.jsx";
import MyRegistrationsPage from "../pages/candidate/MyRegistrationsPage.jsx";
import AdministratorDashboard from "../pages/administrator/AdministratorDashboard.jsx";
import ManageTermsPage from "../pages/administrator/ManageTermsPage.jsx";
import ManagePricesPage from "../pages/administrator/ManagePricesPage.jsx";
import RegistrationsPage from "../pages/administrator/RegistrationsPage.jsx";
import PaymentsPage from "../pages/administrator/PaymentsPage.jsx";

function AppRoutes() {
    return (
        <Routes>
            <Route path="/" element={<Navigate to="/login" replace />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            <Route
                path="/candidate"
                element={
                    <ProtectedRoute allowedRoles={["candidate"]}>
                        <CandidateLayout />
                    </ProtectedRoute>
                }
            >
                <Route index element={<CandidateDashboard />} />
                <Route path="terms" element={<AvailableTermsPage />} />
                <Route path="registrations" element={<MyRegistrationsPage />} />
                <Route path="registrations/new" element={<CreateRegistrationPage />} />
            </Route>

            <Route
                path="/admin"
                element={
                    <ProtectedRoute allowedRoles={["administrator"]}>
                        <AdministratorLayout />
                    </ProtectedRoute>
                }
            >
                <Route index element={<AdministratorDashboard />} />
                <Route path="terms" element={<ManageTermsPage />} />
                <Route path="prices" element={<ManagePricesPage />} />
                <Route path="registrations" element={<RegistrationsPage />} />
                <Route path="payments" element={<PaymentsPage />} />
            </Route>

            <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
    );
}

export default AppRoutes;
