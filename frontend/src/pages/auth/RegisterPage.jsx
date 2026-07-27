

import {Link} from "react-router-dom";
import './LoginPage.css'

function RegisterPage(){
    return (
        <main className="login-page">
            <section className="login-form">
                <h1>Register for the Entrance Exam</h1>
                <p className="welcome-text">
                    Candidate registration form will be connected to POST /api/candidates.
                </p>
                <p className="registration-text">
                    Already have an account? <Link to="/login">Login</Link>
                </p>
            </section>
        </main>
    );
}


export default RegisterPage;
