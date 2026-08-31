import {useState} from "react";
import {Link, Navigate, useLocation, useNavigate} from "react-router-dom";
import {useAuth} from "../../context/useAuth.js";
import {getHomePathForRole} from "../../utils/roleUtils.js";
import './LoginPage.css'

function LoginPage(){
    const {user, login} = useAuth();
    const navigate = useNavigate();
    const location = useLocation();
    const [email,setEmail] = useState('')
    const [password,setPassword] = useState('')
    const [emailError, setEmailError] = useState('')
    const [passwordError, setPasswordError] = useState('')
    const [loginError, setLoginError] = useState('')
    const [isSubmitting, setIsSubmitting] = useState(false)

    if (user) {
        return <Navigate to={getHomePathForRole(user.role)} replace />;
    }

    async function handleSubmit(e) {
        e.preventDefault();

        setEmailError('')
        setPasswordError('')
        setLoginError('')

        if (!email.trim()) {
            setEmailError('Please enter your email address.')
        }

        if (!password.trim()) {
            setPasswordError('Please enter your password.')
        }

        if (!email.trim() || !password.trim()) {
            return;
        }

        try {
            setIsSubmitting(true)
            const loggedUser = await login({email, password});
            const redirectTo = location.state?.from?.pathname || getHomePathForRole(loggedUser.role);

            navigate(redirectTo, {replace: true});
        } catch (error) {
            setLoginError(error.response?.data?.message || "Login service is not available. Please try again later.")
        } finally {
            setIsSubmitting(false)
        }
    }

    return(
        <main className="login-page">
            <form className="login-form" onSubmit={handleSubmit} noValidate>
                <img className="auth-logo" src="/njt-logo.png" alt="NJT" />
                <h1>Entrance Exam Application</h1>

                <label>
                    Email address
                    <input
                        type="email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        placeholder="email@email.com"
                    />
                    {emailError && <span className="field-error">{emailError}</span>}
                </label>

                <label>
                    Password
                    <input
                        type="password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        placeholder="Enter your password"
                    />
                    {passwordError && <span className="field-error">{passwordError}</span>}
                </label>

                {loginError && <p className="form-error">{loginError}</p>}

                <button type="submit" disabled={isSubmitting}>
                    {isSubmitting ? 'Logging in...' : 'Login'}
                </button>

                <p className="registration-text">
                    Don&apos;t have an account? <Link to="/register">Register</Link>
                </p>
            </form>
        </main>
    );
}

export default LoginPage;
