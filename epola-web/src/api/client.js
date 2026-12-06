export class ApiError extends Error {
    constructor(status, body) {
        super(body?.message || 'Something went wrong. Please try again')
        this.status = status
        this.code = body?.error
        this.fields = body?.fields || {}
    }
}

const TOKEN_KEY = 'epola.token'

export function getToken() {
    return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token){
     localStorage.setItem(TOKEN_KEY,token)
}

export function clearToken(){
    localStorage.removeItem(TOKEN_KEY)
}

export async function api(path, { method = 'GET', body } = {}) {
    const headers = { Accept: 'application/json' }

    const token = getToken()
    if (token) {
        headers.Authorization = 'Bearer ' + token
    }

    if (body !== undefined) {
        headers['Content-Type'] = 'application/json'
    }

    const res = await fetch('/api' + path, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    })

    if (!res.ok) {
        let data = null
        try {
            data = await res.json()
        } catch {
            data = null
        }
        throw new ApiError(res.status, data)
    }

    if (res.status === 204) {
        return null
    }

    return res.json()
}