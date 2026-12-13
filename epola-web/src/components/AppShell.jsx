import { useEffect, useRef, useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { useBasket } from '../basket/BasketContext.jsx';
import useApi from '../hooks/useApi.js';
import useOnline from '../hooks/useOnline.js';
import { PROFILE_CHANGED } from '../pages/seller/Profile.jsx';
import logo from '../assets/logo-matching.png';
import Icon from './Icon.jsx';
import './AppShell.css';

/**
 * G2: one name per thing ("Prices", "Basket", "Listings").
 * G1: the first four items are the phone tab bar; desktop shows all in the header.
 */
const NAV = {
  BUYER: [
    { to: '/buyer', label: 'Shop', icon: 'shop', end: true },
    { to: '/buyer/find', label: 'Find', icon: 'find' },
    { to: '/buyer/basket', label: 'Basket', icon: 'basket', badge: 'basket' },
    { to: '/buyer/prices', label: 'Prices', icon: 'prices' },
  ],
  SELLER: [
    { to: '/seller', label: 'Dashboard', icon: 'dashboard', end: true },
    { to: '/seller/listings', label: 'Listings', icon: 'listings' },
    { to: '/seller/profile', label: 'Profile', icon: 'profile' },
    { to: '/seller/prices', label: 'Prices', icon: 'prices' },
  ],
};

function useSubtitle(user) {
  // Sellers see where they sell ("Stall B-12 · Zone B"), as in the design.
  const profile = useApi(user?.role === 'SELLER' ? '/sellers/me' : null);
  const { reload } = profile;
  useEffect(() => {
    window.addEventListener(PROFILE_CHANGED, reload);
    return () => window.removeEventListener(PROFILE_CHANGED, reload);
  }, [reload]);
  if (user?.role === 'SELLER') return profile.data?.locationLabel ?? 'Seller';
  return 'Buyer';
}

function UserMenu({ user }) {
  const { signOut } = useAuth();
  const navigate = useNavigate();
  const subtitle = useSubtitle(user);
  const [open, setOpen] = useState(false);
  const ref = useRef(null);

  useEffect(() => {
    if (!open) return undefined;
    const close = (e) => {
      if (!ref.current?.contains(e.target)) setOpen(false);
    };
    const esc = (e) => e.key === 'Escape' && setOpen(false);
    document.addEventListener('mousedown', close);
    document.addEventListener('keydown', esc);
    return () => {
      document.removeEventListener('mousedown', close);
      document.removeEventListener('keydown', esc);
    };
  }, [open]);

  return (
    <div className="user-menu" ref={ref}>
      <button type="button" className="user-chip" aria-expanded={open} aria-haspopup="menu" onClick={() => setOpen((o) => !o)}>
        <span className="avatar" aria-hidden="true">
          {(user.name || '?').trim().charAt(0).toUpperCase()}
        </span>
        <span className="user-text">
          <span className="user-name">{user.name}</span>
          <span className="user-sub">{subtitle}</span>
        </span>
      </button>
      {open && (
        <div className="user-popover" role="menu">
          <button
            type="button"
            role="menuitem"
            onClick={() => {
              signOut();
              navigate('/login', { replace: true });
            }}
          >
            <Icon name="logout" />
            Sign out
          </button>
        </div>
      )}
    </div>
  );
}

function NavItems({ items, className }) {
  const basket = useBasket();
  return items.map((item) => {
    const count = item.badge === 'basket' ? basket.count : 0;
    return (
      <NavLink key={item.to} to={item.to} end={item.end} className={className}>
        <Icon name={item.icon} size={20} />
        <span className="nav-label">{item.label}</span>
        {count > 0 && (
          <span className="badge" aria-label={`${count} item${count === 1 ? '' : 's'}`}>
            {count}
          </span>
        )}
      </NavLink>
    );
  });
}

export default function AppShell() {
  const { user } = useAuth();
  const online = useOnline();
  const items = NAV[user.role] ?? [];
  const tabs = items.filter((i) => !i.desktopOnly);

  return (
    <div className="shell">
      <a href="#main" className="skip-link">
        Skip to content
      </a>
      <header className="app-header">
        <div className="app-header-in">
          <NavLink to="/" className="brand" aria-label="ePola home">
            <img src={logo} alt="ePola" />
          </NavLink>
          <nav className="top-nav" aria-label="Main">
            <NavItems items={items} className="top-nav-link" />
          </nav>
          <UserMenu user={user} />
        </div>
      </header>

      {!online && (
        <div className="offline-banner" role="status">
          <Icon name="offline" />
          You&apos;re offline. ePola needs a connection to load prices and listings.
        </div>
      )}

      <main id="main" className="shell-main" tabIndex={-1}>
        <Outlet />
      </main>

      <nav className="bottom-nav" aria-label="Main">
        <NavItems items={tabs} className="bottom-nav-link" />
      </nav>
    </div>
  );
}
