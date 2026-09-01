import {useState, useEffect} from "react";
import {Link, useNavigate} from "react-router-dom";
import {registerCandidate, exchangeVerificationCode} from "../../services/authService";
import { useAuth } from "../../context/useAuth";
import './LoginPage.css'

const emptyForm = {
    firstName: "",
    lastName: "",
    email: "",
    password: "",
    jmbg: "",
    phone: "",
    address: "",
};


function RegisterPage(){
    const [formData, setFormData] = useState(emptyForm);
    const [fieldErrors, setFieldErrors] = useState({});
    const [registerError, setRegisterError] = useState("");
    const [message, setMessage] = useState("");
    const [isSubmitting, setIsSubmitting] = useState(false);

    // detect ?verified=true or ?code= on return from email verification
    const search = new URLSearchParams(window.location.search);
    const { setAuthFromResponse } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        const code = search.get('code');
        if (code) {
            // attempt exchange
            (async () => {
                setMessage('Verifying your account and signing you in...');
                try {
                    const resp = await exchangeVerificationCode(code);
                    // set auth state using context helper
                    if (setAuthFromResponse) setAuthFromResponse(resp);
                    // remove code from URL
                    const url = new URL(window.location.href);
                    url.searchParams.delete('code');
                    window.history.replaceState({}, document.title, url.toString());
                    // navigate to candidate dashboard
                    navigate('/candidate', { replace: true });
                } catch (ex) {
                    setMessage('Verification failed or code expired. Please login manually.');
                }
            })();
            return;
        }

        const verified = search.get('verified');
        if (verified === 'true' && sessionStorage.getItem('registrationPending')) {
            // clear form only after actual verification
            setFormData(emptyForm);
            sessionStorage.removeItem('registrationPending');
            setMessage('Registration completed successfully. Your email address has been verified and your account is now active.');
        }
    }, []);

    function updateField(field, value) {
        setFormData((currentFormData) => ({...currentFormData, [field]: value}));
        setFieldErrors((currentErrors) => ({...currentErrors, [field]: ""}));
    }

    function validateForm() {
        const nextErrors = {};

        Object.entries(formData).forEach(([field, value]) => {
            if (!value.trim()) {
                nextErrors[field] = "This field is required.";
            }
        });

        if (formData.email.trim() && !formData.email.includes("@")) {
            nextErrors.email = "Please enter a valid email address.";
        }

        setFieldErrors(nextErrors);
        return Object.keys(nextErrors).length === 0;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setRegisterError("");
        setMessage("");

        if (!validateForm()) {
            return;
        }

        setIsSubmitting(true);

        try {
                await registerCandidate({
                firstName: formData.firstName.trim(),
                lastName: formData.lastName.trim(),
                email: formData.email.trim(),
                password: formData.password,
                jmbg: formData.jmbg.trim(),
                phone: formData.phone.trim(),
                address: formData.address.trim(),
            });

            // keep form data visible while waiting for verification
            try {
                sessionStorage.setItem('registrationPending', 'true');
            } catch (e) {}
            setMessage("Registration was created. Please verify your email address to activate your account.");
        } catch (requestError) {
            setRegisterError(requestError.response?.data?.message || "Registration could not be completed.");
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <main className="login-page">
            <form className="login-form register-form" onSubmit={handleSubmit} noValidate>
                <img className="auth-logo" src="/njt-logo.png" alt="NJT" />
                <h1>Register for the Entrance Exam</h1>

                <div className="form-row">
                    <label>
                        First name
                        <input
                            value={formData.firstName}
                            onChange={(event) => updateField("firstName", event.target.value)}
                            placeholder="Enter first name"
                        />
                        {fieldErrors.firstName && <span className="field-error">{fieldErrors.firstName}</span>}
                    </label>

                    <label>
                        Last name
                        <input
                            value={formData.lastName}
                            onChange={(event) => updateField("lastName", event.target.value)}
                            placeholder="Enter last name"
                        />
                        {fieldErrors.lastName && <span className="field-error">{fieldErrors.lastName}</span>}
                    </label>
                </div>

                <label>
                    Email address
                    <input
                        type="email"
                        value={formData.email}
                        onChange={(event) => updateField("email", event.target.value)}
                        placeholder="email@email.com"
                    />
                    {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
                </label>

                <label>
                    Password
                    <input
                        type="password"
                        value={formData.password}
                        onChange={(event) => updateField("password", event.target.value)}
                        placeholder="Enter password"
                    />
                    {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
                </label>

                <label>
                    JMBG
                    <input
                        inputMode="numeric"
                        maxLength={13}
                        value={formData.jmbg}
                        onChange={(event) => updateField("jmbg", event.target.value)}
                        placeholder="Enter 13-digit JMBG"
                    />
                    {fieldErrors.jmbg && <span className="field-error">{fieldErrors.jmbg}</span>}
                </label>

                <label>
                    Phone
                    <input
                        value={formData.phone}
                        onChange={(event) => updateField("phone", event.target.value)}
                        placeholder="Enter phone number"
                    />
                    {fieldErrors.phone && <span className="field-error">{fieldErrors.phone}</span>}
                </label>

                <label>
                    Address
                    <input
                        value={formData.address}
                        onChange={(event) => updateField("address", event.target.value)}
                        placeholder="Enter address"
                    />
                    {fieldErrors.address && <span className="field-error">{fieldErrors.address}</span>}
                </label>

                {message && <p className="form-success">{message}</p>}
                {registerError && <p className="form-error">{registerError}</p>}

                <button type="submit" disabled={isSubmitting}>
                    {isSubmitting ? "Registering..." : "Register"}
                </button>

                {message === 'Registration completed successfully. Your email address has been verified and your account is now active.' && (
                    <p className="registration-text">
                        <Link to="/login" className="btn">Go to Login</Link>
                    </p>
                )}

                <p className="registration-text">
                    Already have an account? <Link to="/login">Login</Link>
                </p>
            </form>
        </main>
    );
}


export default RegisterPage;
