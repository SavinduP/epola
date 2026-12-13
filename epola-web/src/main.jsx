import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { BasketProvider } from './basket/BasketContext'
import { ToastProvider } from './components/Toast.jsx'
import App from './App.jsx'
import './styles/global.css'

createRoot(document.getElementById('root')).render(
    <StrictMode>
        <BrowserRouter>
            <AuthProvider>
                <ToastProvider>
                    <BasketProvider>
                        <App />
                    </BasketProvider>
                </ToastProvider>
            </AuthProvider>
        </BrowserRouter>
    </StrictMode>,
)