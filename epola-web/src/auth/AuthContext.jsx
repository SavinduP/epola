import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { setSessionExpiredHandler } from '../api/client.js'

const KEY = 'epola-session'
const AuthContext = createContext(null)

function readSession() {
    try {
        const raw = localStorage.getItem(KEY) ?? sessionStorage.getItem(KEY)
        return raw ? JSON.parse(raw) : null
    } catch {
        return null
    }
}

/** The signed-in user: { token, userId, role, name }. Saved per device when "keep me signed in" is ticked. */
export function AuthProvider({ children }) {
    const [user, setUser] = useState(readSession)

    const signIn = useCallback((session, remember) => {
        try {
            (remember ? localStorage : sessionStorage).setItem(KEY, JSON.stringify(session))
        } catch {
            // storage blocked: the session lives in memory only
        }
        setUser(session)
    }, [])

    const signOut = useCallback(() => {
        try {
            localStorage.removeItem(KEY)
            sessionStorage.removeItem(KEY)
        } catch {
            // ignore
        }
        setUser(null)
    }, [])

    // A 401 on a signed-in call means the token expired: sign out so the app shows the sign-in page.
    useEffect(() => {
        setSessionExpiredHandler(() => {
            signOut()
        })
        return () => setSessionExpiredHandler(null)
    }, [signOut])

    const value = useMemo(() => ({ user, signIn, signOut }), [user, signIn, signOut])
    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
    return useContext(AuthContext)
}

/** Token for the API client, read outside React. */
export function currentToken() {
    return readSession()?.token ?? null
}