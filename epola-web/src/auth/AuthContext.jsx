import { createContext, useContext, useState } from 'react'
import { setToken, clearToken } from '../api/client'

const USER_KEY = 'epola.user'

const AuthContext = createContext(null)

function loadUser() {
    const saved = localStorage.getItem(USER_KEY)
    return saved ? JSON.parse(saved) : null
}

export function AuthProvider({ children }) {
    const [user, setUser] = useState(loadUser)

    function signIn(session) {
        setToken(session.token)
        const u = { userId: session.userId, role: session.role, name: session.name }
        localStorage.setItem(USER_KEY, JSON.stringify(u))
        setUser(u)
        return u
    }


    function signOut() {
        clearToken()
        localStorage.removeItem(USER_KEY)
        setUser(null)
    }

    return (
        <AuthContext.Provider value={{ user, signIn, signOut }}>
            {children}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    return useContext(AuthContext)
}