import { Link, useNavigate } from 'react-router-dom';
import Icon from './Icon.jsx';

/** G6: the seller's phone as a tap-to-call link (no "Call sellers" dead end). */
export function PhoneLink({ phone, children }) {
  if (!phone) return null;
  const pretty = phone.length === 10 ? `${phone.slice(0, 3)} ${phone.slice(3, 6)} ${phone.slice(6)}` : phone;
  return (
    <a href={`tel:${phone}`} className="row" style={{ '--gap': '6px', fontWeight: 700, minHeight: 'var(--tap)' }}>
      <Icon name="phone" size={18} />
      {children ?? pretty}
    </a>
  );
}

/** "Back" link; `to = -1` goes to the previous page in history. */
export function BackLink({ to, label }) {
  const navigate = useNavigate();
  if (to === -1) {
    return (
      <button type="button" className="back-link link-btn" style={{ textDecoration: 'none' }} onClick={() => navigate(-1)}>
        <Icon name="back" size={18} />
        {label}
      </button>
    );
  }
  return (
    <Link to={to} className="back-link">
      <Icon name="back" size={18} />
      {label}
    </Link>
  );
}

/** Page title, one line of help, and the page's actions on the right. */
export function PageHeader({ title, subtitle, back, children }) {
  return (
    <div className="page-header">
      <div className="stack" style={{ '--gap': '6px' }}>
        {back && <BackLink to={back.to} label={back.label} />}
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
      {children && <div className="action-bar">{children}</div>}
    </div>
  );
}

/** Buyer flow: Pick items → Set kg → Choose option. `current` is 1, 2 or 3. */
export function StepBar({ current }) {
  const steps = ['Pick items', 'Set kg', 'Choose option'];
  return (
    <ol className="step-bar" aria-label={`Step ${current} of ${steps.length}`}>
      {steps.map((s, i) => {
        const n = i + 1;
        const state = n < current ? 'done' : n === current ? 'current' : 'todo';
        return (
          <li key={s} className={state} aria-current={state === 'current' ? 'step' : undefined}>
            <span className="step-num">{state === 'done' ? <Icon name="check" size={14} strokeWidth={3} /> : n}</span>
            <span className="step-label">{s}</span>
          </li>
        );
      })}
    </ol>
  );
}
