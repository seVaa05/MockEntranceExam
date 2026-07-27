function Welcome({user, onLogout}) {
    return (
        <main className="login-page">
            <section className="login-form">
                <h1>Welcome, {user.firstName}!</h1>
                <p className="welcome-text">
                    You are logged in as {user.role}.
                </p>
                <button type="button" onClick={onLogout}>Logout</button>
            </section>
        </main>
    )
}

export default Welcome
