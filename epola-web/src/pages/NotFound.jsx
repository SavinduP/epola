import { Link } from "react-router-dom";
import { useAuth } from '../auth/AuthContext.jsx';
import Icon from '../components/Icon.jsx';
import logo from '../assets/logo-matching.png';


export default function NotFound({ notAllowed = false, inShell = false }) {
  const { user } = useAuth();

  const Wrapper = inShell ? 'div' : 'main';
  return (
    <Wrapper className={`page status-page${inShell ? ' in-shell' : ''}`}>
      <img src={logo} alt="ePola" className="status-logo" />
      <div className="card stack center" style={{ alignItems: 'center' }}>
        <Icon name={notAllowed ? 'alert' : 'map'} size={48} />
        <h1>{notAllowed ? 'This page is not for your account' : 'Page not found'}</h1>
        <p className="muted">
          {notAllowed
            ? `You are signed in as a ${user?.role === 'SELLER' ? 'seller' : 'buyer'}. Buyers and sellers see different pages in ePola.`
            : 'The link may be old, or the page has moved.'}
        </p>
        <Link className="btn" to="/">
          {user ? 'Go to my start page' : 'Sign in'}
        </Link>
      </div>
    </Wrapper>
  );
}
