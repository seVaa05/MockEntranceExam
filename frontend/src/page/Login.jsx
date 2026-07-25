import {useState} from "react";
import './Login.css'

function Login(){
    const [email,setEmail] = useState('')
    const [password,setPassword] = useState('')

    function handleSubmit(e){
        e.preventDefault()
        console.log('Login:',{email,password})
        setEmail('')
        setPassword('')
    }

    return(
        <main className="login-page">
            <form className="login-form" onSubmit={handleSubmit}>
                <h1>Login</h1>
                <label>
                    Email: <input type="email" value={email}
                    onChange={(e)=>setEmail(e.target.value)}
                    required
                    placeholder="Email"/>
                </label>
                <label>
                    Password: <input type="password" value={password} onChange={(e)=>setPassword(e.target.value)}
                    required
                placeholder="Password"/>
                </label>
                <button type="submit">Login</button>
                <label className="registration-text">
                    Doesn't have account? <a href="./Registration.tsx">Register now!</a>
                </label>
            </form>
        </main>
    );
}

export default Login;