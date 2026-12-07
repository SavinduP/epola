/**
 * Status as text and colour together (colour is never the only signal).
 * Covers the two listing statuses.
 */
const STYLES = {
    AVAILABLE: { label: 'Available', bg: 'var(--tint)', fg: 'var(--green)' },
    SOLD_OUT: { label: 'Sold out', bg: '#ECEFEA', fg: 'var(--muted)' },
};

export default function StatusPill({ status, label }) {
    const s = STYLES[status] ?? { label: status, bg: '#ECEFEA', fg: 'var(--muted)' };
    return (
        <span className="pill" style={{ background: s.bg, color: s.fg }}>
      {label ?? s.label}
    </span>
    );
}