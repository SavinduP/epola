export class ApiError extends Error {
    constructor(status, body) {
        super(body?.message || 'Something went wrong. Please try again')
        this.status = status
        this.code = body?.error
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