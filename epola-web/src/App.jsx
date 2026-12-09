import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './auth/AuthContext'
import RequireRole from './auth/RequireRole'
import Login from './pages/Login.jsx'
import NotFound from './pages/NotFound.jsx'
import Find from './pages/buyer/Find'
import Shop from './pages/buyer/Shop.jsx'

function ComingSoon({ title }) {
    return <h2>{title}: coming soon</h2>
}

function StartPage() {
    const { user } = useAuth()
    if (!user) return <Navigate to="/login" replace />
    return <Navigate to={user.role === 'SELLER' ? '/seller' : '/buyer'} replace />
}

export default function App() {
    return (
        <Routes>
            <Route path="/" element={<StartPage />} />
            <Route path="/login" element={<Login />} />

            <Route element={<RequireRole role="BUYER" />}>
                <Route path="/buyer" element={<Shop />} />
                <Route path="/buyer/find" element={<Find />} />
                <Route path="/buyer/listings/:id" element={<ComingSoon title="Listing details" />} />
                <Route path="/buyer/basket" element={<ComingSoon title="Basket & options" />} />
                <Route path="/buyer/prices" element={<ComingSoon title="Prices" />} />
                <Route path="/buyer/sellers/:id" element={<ComingSoon title="Seller profile" />} />
            </Route>

            <Route element={<RequireRole role="SELLER" />}>
                <Route path="/seller" element={<ComingSoon title="Dashboard" />} />
                <Route path="/seller/listings" element={<ComingSoon title="My listings" />} />
                <Route path="/seller/profile" element={<ComingSoon title="Stall profile" />} />
                <Route path="/seller/prices" element={<ComingSoon title="Prices" />} />
            </Route>

            <Route path="*" element={<NotFound />} />
        </Routes>
    )
}