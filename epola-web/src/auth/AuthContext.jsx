import { createContext, useContext, useState } from 'react'
import { api, setToken, clearToken } from '../api/client'

const USER_KEY = 'epola.user'

const AuthContext = createContext(null)

function loadUser() {
    const saved = localStorage.getItem(USER_KEY)
    return saved ? JSON.parse(saved) : null
}

export function AuthProvider({ children }) {
    const [user, setUser] = useState(loadUser)

    async function login(email, password) {
        const data = await api('/auth/login', { method: 'POST', body: { email, password } })
        setToken(data.token)
        const u = { userId: data.userId, role: data.role, name: data.name }
        localStorage.setItem(USER_KEY, JSON.stringify(u))
        setUser(u)
        return u
    }

    function logout() {
        clearToken()
        localStorage.removeItem(USER_KEY)
        setUser(null)
    }

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    return useContext(AuthContext)
}