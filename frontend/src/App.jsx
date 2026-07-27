import {useState} from "react";
import Login from "./page/Login.jsx";
import Welcome from "./page/Welcome.jsx";
import './App.css'

function App(){
  const [user, setUser] = useState(() => {
    const storedUser = localStorage.getItem('user')
    return storedUser ? JSON.parse(storedUser) : null
  })

  function handleLogout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
  }

  return(
      <>
        {user ? <Welcome user={user} onLogout={handleLogout}/> : <Login onLogin={setUser}/>}
      </>
  )
}

export default App;
