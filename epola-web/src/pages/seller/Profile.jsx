import { useEffect, useState } from 'react';
import { api } from '../../api/client.js';
import { PageHeader } from '../../components/Bits.jsx';
import { SelectField, TextField } from '../../components/Fields.jsx';
import { ErrorState, LoadingState } from '../../components/States.jsx';
import useAction from '../../hooks/useAction.js';
import useApi from '../../hooks/useApi.js';
import './seller.css';

export const PROFILE_CHANGED = 'epola:profile-changed';

function toForm(s) {
    return {
        displayName: s.displayName ?? '',
        phone: s.phone ?? '',
        about: s.about ?? '',
        stallCode: s.stallCode ?? '',
        zone: s.zone ?? '',
        farmLocation: s.farmLocation ?? '',
        farmSize: s.farmSize ?? '',
    };
}

function check(f, stall) {
    const e = {};
    if (!f.displayName.trim()) e.displayName = 'Please enter the name buyers will see';
    if (!/^07\d{8}$/.test(f.phone.replace(/\s/g, ''))) e.phone = 'Phone must look like 07XXXXXXXX';
    if (stall && !/^[A-Za-z]-\d{1,2}$/.test(f.stallCode.trim())) e.stallCode = 'Stall number must look like B-12';
    if (stall && !f.zone) e.zone = 'Please choose your zone';
    if (!stall && !f.farmLocation.trim()) e.farmLocation = 'Please enter where your farm is';
    return e;
}

/**
 * Stall profile (design "sprofile"). The seller type is read-only now (the
 * design let sellers switch it). The buyer preview updates as the seller types.
 */
export default function Profile() {
    const me = useApi('/sellers/me');
    const listings = useApi('/listings/mine');
    const saver = useAction();
    const [form, setForm] = useState(null);

    useEffect(() => {
        if (me.data) setForm(toForm(me.data));
    }, [me.data]);

    if (me.loading && !me.data) return <LoadingState label="Loading your profile…" />;
    if (!me.data) {
        return (
            <div className="page">
                <ErrorState error={me.error} onRetry={me.reload} />
            </div>
        );
    }
    if (!form) return null;

    const s = me.data;
    const stall = s.type === 'STALLHOLDER';
    const set = (name) => (value) => {
        setForm((f) => ({ ...f, [name]: value }));
        saver.clearFieldError(name);
    };
    const availableCount = (listings.data ?? []).filter((l) => l.status === 'AVAILABLE').length;
    const where = stall ? `Stall ${form.stallCode.toUpperCase() || '–'} · Zone ${form.zone || '–'}` : form.farmLocation || '–';

    async function save(e) {
        e.preventDefault();
        const problems = check(form, stall);
        if (Object.keys(problems).length) {
            saver.setFieldErrors(problems);
            return;
        }
        const body = {
            displayName: form.displayName.trim(),
            phone: form.phone.replace(/\s/g, ''),
            about: form.about.trim() || null,
            stallCode: stall ? form.stallCode.trim().toUpperCase() : null,
            zone: stall ? form.zone : null,
            farmLocation: stall ? null : form.farmLocation.trim(),
            farmSize: stall ? null : form.farmSize.trim() || null,
        };
        const res = await saver.run(() => api('/sellers/me', { method: 'PUT', body }), 'Profile saved. Buyers see the new details now');
        if (res.ok) {
            me.reload();
            window.dispatchEvent(new Event(PROFILE_CHANGED));
        }
    }

    return (
        <form className="page has-sticky-action" onSubmit={save} noValidate>
            <PageHeader title="Stall profile" subtitle="This is what buyers see when they open your stall.">
                <button type="submit" className="btn" disabled={saver.busy}>
                    {saver.busy ? 'Saving…' : 'Save profile'}
                </button>
            </PageHeader>

            <div className="layout-side">
                <div className="stack">
                    <section className="card stack" style={{ '--gap': '12px' }} aria-labelledby="type-title">
                        <h2 id="type-title">Seller type</h2>
                        <div className="type-card">
                            <b className="strong">{stall ? 'Stallholder' : 'Farmer'}</b>
                            <span className="small muted">
                {stall
                    ? 'You have a fixed stall at the Dambulla Economic Centre.'
                    : 'You grow the produce and bring it to the market yourself.'}
              </span>
                        </div>
                        <p className="small muted">Your seller type was set when you joined. Ask the ePola team if it needs to change.</p>
                    </section>

                    <section className="card stack" style={{ '--gap': '14px' }} aria-labelledby="details-title">
                        <h2 id="details-title">Details</h2>
                        <div className="form-grid">
                            <TextField label="Name buyers see" value={form.displayName} onChange={set('displayName')} error={saver.fieldErrors.displayName} maxLength={100} />
                            <TextField label="Phone" type="tel" inputMode="tel" value={form.phone} onChange={set('phone')} error={saver.fieldErrors.phone} placeholder="07X XXX XXXX" />
                        </div>
                        {stall ? (
                            <div className="form-grid">
                                <TextField label="Stall number" value={form.stallCode} onChange={set('stallCode')} error={saver.fieldErrors.stallCode} placeholder="e.g. B-12" />
                                <SelectField
                                    label="Zone"
                                    value={form.zone}
                                    onChange={set('zone')}
                                    error={saver.fieldErrors.zone}
                                    placeholder="Choose zone"
                                    options={['A', 'B', 'C', 'D'].map((z) => ({ value: z, label: `Zone ${z}` }))}
                                />
                            </div>
                        ) : (
                            <div className="form-grid">
                                <TextField label="Farm location" value={form.farmLocation} onChange={set('farmLocation')} error={saver.fieldErrors.farmLocation} />
                                <TextField label="Farm size (optional)" value={form.farmSize} onChange={set('farmSize')} error={saver.fieldErrors.farmSize} placeholder="e.g. 3 acres" />
                            </div>
                        )}
                        <div className={`field${saver.fieldErrors.about ? ' invalid' : ''}`}>
                            <label htmlFor="about">About your {stall ? 'stall' : 'farm'} (optional)</label>
                            <textarea
                                id="about"
                                className="textarea"
                                rows={3}
                                maxLength={500}
                                value={form.about}
                                onChange={(e) => set('about')(e.target.value)}
                                placeholder="e.g. Wholesale vegetables since 2012. Bulk orders packed in crates."
                            />
                            <span className="hint">{form.about.length} / 500</span>
                            {saver.fieldErrors.about && <span className="error">{saver.fieldErrors.about}</span>}
                        </div>
                    </section>
                </div>

                <aside className="stack side-sticky">
                    <section className="card stack preview-card" style={{ '--gap': '12px' }} aria-label="Buyer preview">
                        <span className="preview-eyebrow">BUYER PREVIEW</span>
                        <div className="row" style={{ '--gap': '12px' }}>
                            <span className="avatar-lg">{(form.displayName || '?').charAt(0)}</span>
                            <div>
                                <b className="strong">{form.displayName || 'Your name'}</b>
                                <p className="small">
                                    {stall ? 'Stallholder' : 'Farmer'} · {where}
                                </p>
                            </div>
                        </div>
                        <div className="row" style={{ '--gap': '8px' }}>
              <span className="pill" style={{ background: 'var(--lime)', color: 'var(--deep)' }}>
                {availableCount} item{availableCount === 1 ? '' : 's'} available
              </span>
                        </div>
                        {form.about && <p className="small">{form.about}</p>}
                    </section>
                    <div className="action-bar sticky phone-only">
                        <button type="submit" className="btn block" disabled={saver.busy}>
                            {saver.busy ? 'Saving…' : 'Save profile'}
                        </button>
                    </div>
                </aside>
            </div>
        </form>
    );
}