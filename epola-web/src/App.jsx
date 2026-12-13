import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext.jsx';
import RequireRole from './auth/RequireRole.jsx';
import AppShell from './components/AppShell.jsx';
import Login from './pages/Login.jsx';
import NotFound from './pages/NotFound.jsx';
import Prices from './pages/Prices.jsx';
import UiGallery from './pages/UiGallery.jsx';
import Basket from './pages/buyer/Basket.jsx';
import Find from './pages/buyer/Find.jsx';
import ListingDetails from './pages/buyer/ListingDetails.jsx';
import SellerProfile from './pages/buyer/SellerProfile.jsx';
import Shop from './pages/buyer/Shop.jsx';
import Dashboard from './pages/seller/Dashboard.jsx';
import Listings from './pages/seller/Listings.jsx';
import Profile from './pages/seller/Profile.jsx';

/** Sends a signed-in user to their own start page, everyone else to sign-in. */
function StartPage() {
    const { user } = useAuth();
    if (!user) return <Navigate to="/login" replace />;
    return <Navigate to={user.role === 'SELLER' ? '/seller' : '/buyer'} replace />;
}

/*
 * Pages from PLAN.md 3.3 (owner in brackets):
 * buyer  — Shop (M4), Find produce (M3), Listing details (M3), Basket (M4),
 *          Prices (M6), Stall profile for buyers (M1)
 * seller — Dashboard (M6), My listings (M3), Stall profile (M1), Prices (M6)
 * common — Sign in (M2), 404 / not allowed (M7)
 */
export default function App() {
    return (
        <Routes>
            <Route path="/" element={<StartPage />} />
            <Route path="/login" element={<Login />} />
            {import.meta.env.DEV && <Route path="/ui" element={<UiGallery />} />}

            <Route element={<RequireRole role="BUYER" />}>
                <Route path="/buyer" element={<AppShell />}>
                    <Route index element={<Shop />} />
                    <Route path="find" element={<Find />} />
                    <Route path="listings/:id" element={<ListingDetails />} />
                    <Route path="basket" element={<Basket />} />
                    <Route path="prices" element={<Prices />} />
                    <Route path="sellers/:id" element={<SellerProfile />} />
                    <Route path="*" element={<NotFound inShell />} />
                </Route>
            </Route>
            <Route element={<RequireRole role="SELLER" />}>
                <Route path="/seller" element={<AppShell />}>
                    <Route index element={<Dashboard />} />
                    <Route path="listings" element={<Listings />} />
                    <Route path="profile" element={<Profile />} />
                    <Route path="prices" element={<Prices />} />
                    <Route path="*" element={<NotFound inShell />} />
                </Route>
            </Route>

            <Route path="*" element={<NotFound />} />
        </Routes>
    );
}