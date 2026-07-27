import {useState} from "react";
import './Login.css'

function Login({onLogin}){
    const [email,setEmail] = useState('')
    const [password,setPassword] = useState('')
    const [emailError, setEmailError] = useState('')
    const [passwordError, setPasswordError] = useState('')
    const [loginError, setLoginError] = useState('')
    const [isSubmitting, setIsSubmitting] = useState(false)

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

            const response = await fetch("http://localhost:8080/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({email, password})
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => null)
                setLoginError(errorData?.message || "Invalid email or password.")
                return;
            }

            const data = await response.json();

            localStorage.setItem("token", data.token);
            localStorage.setItem("user", JSON.stringify(data));

            onLogin(data)
        } catch {
            setLoginError("Login service is not available. Please try again later.")
        } finally {
            setIsSubmitting(false)
        }
    }

    return(
        <main className="login-page">
            <form className="login-form" onSubmit={handleSubmit} noValidate>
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
                    Don&apos;t have an account? <a href="/register">Register</a>
                </p>
            </form>
        </main>
    );
}

export default Login;
