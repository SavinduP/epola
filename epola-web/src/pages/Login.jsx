import { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { api } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { SelectField, TextField } from '../components/Fields.jsx';
import Icon from '../components/Icon.jsx';
import useAction from '../hooks/useAction.js';
import logo from '../assets/logo.png';
import './Login.css';

const EMPTY_REGISTER = {
  role: 'BUYER',
  fullName: '',
  businessName: '',
  phone: '',
  email: '',
  password: '',
  sellerType: '',
  stallCode: '',
  zone: '',
  farmLocation: '',
  farmSize: '',
};

/** Where a user lands after signing in: the page they first asked for, else their start page. */
function startPath(role, from) {
  const home = role === 'SELLER' ? '/seller' : '/buyer';
  return from && from.startsWith(home) ? from : home;
}

/** A two-way choice shown as two large cards (buyer/seller, farmer/stallholder). */
function ChoiceCards({ legend, value, onChange, options, error }) {
  return (
    <fieldset className={`choice-cards${error ? ' invalid' : ''}`}>
      <legend>{legend}</legend>
      <div className="choice-cards-row">
        {options.map((o) => (
          <label key={o.value} className={`choice-card${value === o.value ? ' on' : ''}`}>
            <input
              type="radio"
              name={legend}
              value={o.value}
              checked={value === o.value}
              onChange={() => onChange(o.value)}
            />
            <b>{o.label}</b>
            <span>{o.sub}</span>
          </label>
        ))}
      </div>
      {error && <span className="error">{error}</span>}
    </fieldset>
  );
}

function PasswordField({ label, value, onChange, error, autoComplete }) {
  const [shown, setShown] = useState(false);
  return (
    <div className="password-field">
      <TextField
        label={label}
        type={shown ? 'text' : 'password'}
        value={value}
        onChange={onChange}
        error={error}
        autoComplete={autoComplete}
        placeholder="At least 8 characters"
      />
      <button
        type="button"
        className="password-toggle"
        aria-pressed={shown}
        aria-label={shown ? 'Hide password' : 'Show password'}
        onClick={() => setShown((s) => !s)}
      >
        {shown ? 'Hide' : 'Show'}
      </button>
    </div>
  );
}

function SignInForm({ onDone, onSwitch }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [remember, setRemember] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    if (!email.trim() || !password) {
      setError('Please enter your email and password');
      return;
    }
    setBusy(true);
    setError('');
    try {
      const session = await api('/auth/login', { method: 'POST', body: { email: email.trim(), password } });
      onDone(session, remember);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="stack" style={{ '--gap': '14px' }} onSubmit={submit} noValidate>
      <div>
        <h2>Welcome back</h2>
        <p className="muted">Sign in to find produce or manage your stall.</p>
      </div>
      <TextField label="Email" type="email" autoComplete="email" value={email} onChange={setEmail} placeholder="you@example.com" />
      <PasswordField label="Password" value={password} onChange={setPassword} autoComplete="current-password" />
      <label className="check-row">
        <input type="checkbox" checked={remember} onChange={(e) => setRemember(e.target.checked)} />
        Keep me signed in on this device
      </label>
      {error && (
        <p className="form-error" role="alert">
          <Icon name="alert" />
          {error}
        </p>
      )}
      <button className="btn block" type="submit" disabled={busy}>
        {busy ? 'Signing in…' : 'Sign in'}
      </button>
      <p className="muted center">
        New to ePola?{' '}
        <button type="button" className="link-btn" onClick={onSwitch}>
          Create an account
        </button>
      </p>
    </form>
  );
}

function RegisterForm({ onDone, onSwitch }) {
  const [f, setF] = useState(EMPTY_REGISTER);
  const { run, busy, fieldErrors, setFieldErrors, clearFieldError } = useAction();
  const set = (name) => (value) => {
    setF((old) => ({ ...old, [name]: value }));
    clearFieldError(name);
  };
  const seller = f.role === 'SELLER';

  /** Quick checks in the browser; the server checks everything again. */
  function check() {
    const e = {};
    if (!f.fullName.trim()) e.fullName = 'Please enter your full name';
    if (!/^07\d{8}$/.test(f.phone.replace(/\s/g, ''))) e.phone = 'Phone must look like 07XXXXXXXX';
    if (!/^\S+@\S+\.\S+$/.test(f.email.trim())) e.email = 'Please enter a valid email';
    if (f.password.length < 8) e.password = 'Password must be at least 8 characters';
    if (seller && !f.sellerType) e.sellerType = 'Please choose Farmer or Stallholder';
    if (seller && f.sellerType === 'STALLHOLDER') {
      if (!/^[A-Za-z]-\d{1,2}$/.test(f.stallCode.trim())) e.stallCode = 'Stall number must look like B-12';
      if (!f.zone) e.zone = 'Please choose your zone';
    }
    if (seller && f.sellerType === 'FARMER' && !f.farmLocation.trim()) e.farmLocation = 'Please enter where your farm is';
    return e;
  }

  async function submit(e) {
    e.preventDefault();
    const problems = check();
    if (Object.keys(problems).length > 0) {
      setFieldErrors(problems);
      return;
    }
    const stall = seller && f.sellerType === 'STALLHOLDER';
    const farm = seller && f.sellerType === 'FARMER';
    const body = {
      role: f.role,
      fullName: f.fullName.trim(),
      businessName: f.businessName.trim() || null,
      phone: f.phone.replace(/\s/g, ''),
      email: f.email.trim(),
      password: f.password,
      sellerType: seller ? f.sellerType : null,
      stallCode: stall ? f.stallCode.trim().toUpperCase() : null,
      zone: stall ? f.zone : null,
      farmLocation: farm ? f.farmLocation.trim() : null,
      farmSize: farm ? f.farmSize.trim() || null : null,
    };
    const res = await run(() => api('/auth/register', { method: 'POST', body }), 'Account created. Welcome to ePola');
    if (res.ok) onDone(res.result, true);
  }

  return (
    <form className="stack" style={{ '--gap': '14px' }} onSubmit={submit} noValidate>
      <div>
        <h2>Join ePola</h2>
        <p className="muted">Buyers find stalls. Sellers reach more buyers.</p>
      </div>
      <ChoiceCards
        legend="I am a"
        value={f.role}
        onChange={set('role')}
        options={[
          { value: 'BUYER', label: 'Buyer', sub: 'Shop, hotel, restaurant' },
          { value: 'SELLER', label: 'Seller', sub: 'Farmer or stall owner' },
        ]}
      />
      {seller && (
        <ChoiceCards
          legend="How do you sell?"
          value={f.sellerType}
          onChange={set('sellerType')}
          error={fieldErrors.sellerType}
          options={[
            { value: 'STALLHOLDER', label: 'Stallholder', sub: 'A fixed stall at the market' },
            { value: 'FARMER', label: 'Farmer', sub: 'I grow and bring my produce' },
          ]}
        />
      )}
      <TextField label="Full name" autoComplete="name" value={f.fullName} onChange={set('fullName')} error={fieldErrors.fullName} />
      <TextField
        label={seller ? 'Name buyers see (optional)' : 'Business name (optional)'}
        autoComplete="organization"
        value={f.businessName}
        onChange={set('businessName')}
        error={fieldErrors.businessName}
        placeholder={seller ? 'e.g. Kamal Farm' : 'e.g. Nimal Stores'}
      />
      <div className="form-grid">
        <TextField
          label="Phone"
          type="tel"
          inputMode="tel"
          autoComplete="tel"
          value={f.phone}
          onChange={set('phone')}
          error={fieldErrors.phone}
          placeholder="07X XXX XXXX"
        />
        <TextField label="Email" type="email" autoComplete="email" value={f.email} onChange={set('email')} error={fieldErrors.email} />
      </div>
      {seller && f.sellerType === 'STALLHOLDER' && (
        <div className="form-grid">
          <TextField label="Stall number" value={f.stallCode} onChange={set('stallCode')} error={fieldErrors.stallCode} placeholder="e.g. B-12" />
          <SelectField
            label="Zone"
            value={f.zone}
            onChange={set('zone')}
            error={fieldErrors.zone}
            placeholder="Choose zone"
            options={['A', 'B', 'C', 'D'].map((z) => ({ value: z, label: `Zone ${z}` }))}
          />
        </div>
      )}
      {seller && f.sellerType === 'FARMER' && (
        <div className="form-grid">
          <TextField label="Farm location" value={f.farmLocation} onChange={set('farmLocation')} error={fieldErrors.farmLocation} placeholder="e.g. Galewela" />
          <TextField label="Farm size (optional)" value={f.farmSize} onChange={set('farmSize')} error={fieldErrors.farmSize} placeholder="e.g. 3 acres" />
        </div>
      )}
      <PasswordField label="Password" value={f.password} onChange={set('password')} error={fieldErrors.password} autoComplete="new-password" />
      <button className="btn block" type="submit" disabled={busy}>
        {busy ? 'Creating account…' : 'Create account'}
      </button>
      <p className="muted center">
        Already have an account?{' '}
        <button type="button" className="link-btn" onClick={onSwitch}>
          Sign in
        </button>
      </p>
    </form>
  );
}

/** Sign in and create account (design page "login"), with per-field errors and the seller type step. */
export default function Login() {
  const { user, signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [mode, setMode] = useState('login');

  if (user) return <Navigate to={startPath(user.role, null)} replace />;

  function done(session, remember) {
    signIn(session, remember);
    navigate(startPath(session.role, location.state?.from), { replace: true });
  }

  return (
    <div className="login">
      <section className="login-brand">
        <div className="login-logo-pill">
          <img src={logo} alt="ePola" />
        </div>
        <div className="login-brand-text">
          <span className="login-eyebrow">DAMBULLA ECONOMIC CENTRE</span>
          <h1>
            Tell us your list.
            <br />
            We find the best stalls.
          </h1>
        </div>
        <ul>
          <li>
            <b>Three best options</b>
            <span>Lowest total, fewest stalls or one stop.</span>
          </li>
          <li>
            <b>Your route through the market</b>
            <span>Which stall to visit for each item, and what you pay.</span>
          </li>
          <li>
            <b>Today&apos;s market prices</b>
            <span>Average, low, high and the 7-day trend.</span>
          </li>
        </ul>
        <p className="login-tag">Find it. Compare it. Buy it.</p>
      </section>

      <section className="login-form-wrap">
        <div className="card login-card">
          <div className="segmented" role="tablist" aria-label="Sign in or create account">
            <button type="button" role="tab" aria-selected={mode === 'login'} onClick={() => setMode('login')}>
              Sign in
            </button>
            <button type="button" role="tab" aria-selected={mode === 'register'} onClick={() => setMode('register')}>
              Create account
            </button>
          </div>
          {mode === 'login' ? (
            <SignInForm onDone={done} onSwitch={() => setMode('register')} />
          ) : (
            <RegisterForm onDone={done} onSwitch={() => setMode('login')} />
          )}
        </div>
      </section>
    </div>
  );
}
