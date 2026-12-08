import { currentToken } from '../auth/AuthContext.jsx'

const FALLBACK = {
    503: 'Part of ePola is starting up or down right now. Please try again in a moment',
    504: 'ePola took too long to answer. Please try again',
}

/** Error thrown for any non-2xx answer, carrying the common ePola error JSON. */
export class ApiError extends Error {
    constructor(status, body) {
        super(body?.message || FALLBACK[status] || 'Something went wrong. Please try again')
        this.status = status
        this.code = body?.error
        this.fields = body?.fields || {}
    }
}

let onSessionExpired = null

/** AuthProvider registers this: a 401 on a signed-in request means the token is no longer valid. */
export function setSessionExpiredHandler(handler) {
    onSessionExpired = handler
}

/**
 * Calls the API gateway (proxied from /api in development).
 * Adds the JWT, sends and reads JSON, and turns error answers into ApiError.
 * Network failures become an "offline" ApiError (status 0) the page can show.
 */
export async function api(path, { method = 'GET', body, signal } = {}) {
    const headers = { Accept: 'application/json' }
    const token = currentToken()
    if (token) headers.Authorization = `Bearer ${token}`
    if (body !== undefined) headers['Content-Type'] = 'application/json'

    let res
    try {
        res = await fetch(`/api${path}`, {
            method,
            headers,
            body: body === undefined ? undefined : JSON.stringify(body),
            signal,
        })
    } catch (e) {
        if (e.name === 'AbortError') throw e
        throw new ApiError(0, {
            error: 'OFFLINE',
            message: navigator.onLine ? 'ePola is not reachable right now. Please try again' : "You're offline, try again",
        })
    }

    const text = await res.text()
    let data = null
    try {
        data = text ? JSON.parse(text) : null
    } catch {
        data = null
    }
    if (!res.ok) {
        if (res.status === 401 && token && onSessionExpired) onSessionExpired()
        throw new ApiError(res.status, data)
    }
    return data
}