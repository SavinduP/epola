import { useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../../api/client.js';
import { PageHeader } from '../../components/Bits.jsx';
import BottomSheet from '../../components/BottomSheet.jsx';
import DataTable from '../../components/DataTable.jsx';
import { NumberField, SelectField, TextField } from '../../components/Fields.jsx';
import Icon from '../../components/Icon.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { EmptyState, ErrorState, LoadingState } from '../../components/States.jsx';
import StatusPill from '../../components/StatusPill.jsx';
import useAction from '../../hooks/useAction.js';
import useApi from '../../hooks/useApi.js';
import useCatalog from '../../hooks/useCatalog.js';
import { formatKg, formatRs } from '../../utils/format.js';
import { useQuickUpdate } from './Dashboard.jsx';
import './seller.css';

const EMPTY = { produceId: '', gradeNote: '', pricePerKg: null, qtyKg: null, minOrderKg: 10 };

function fromListing(l) {
  return {
    produceId: String(l.produceId),
    gradeNote: l.gradeNote ?? '',
    pricePerKg: Number(l.pricePerKg),
    qtyKg: l.qtyKg,
    minOrderKg: l.minOrderKg,
  };
}

function check(f, isNew) {
  const e = {};
  if (isNew && !f.produceId) e.produceId = 'Please choose the produce';
  if (f.pricePerKg == null) e.pricePerKg = 'Please enter the price per kg';
  else if (f.pricePerKg <= 0) e.pricePerKg = 'Price must be more than Rs 0';
  if (f.qtyKg == null) e.qtyKg = 'Please enter the quantity';
  else if (f.qtyKg < 1 || !Number.isInteger(f.qtyKg)) e.qtyKg = 'Quantity must be a whole number of at least 1 kg';
  if (f.minOrderKg == null) e.minOrderKg = 'Please enter the minimum order';
  else if (f.minOrderKg < 1 || !Number.isInteger(f.minOrderKg)) e.minOrderKg = 'Minimum order must be a whole number of at least 1 kg';
  else if (f.qtyKg != null && f.minOrderKg > f.qtyKg) e.minOrderKg = "Minimum order can't be more than your stock";
  return e;
}

export default function Listings() {
  const mine = useApi('/listings/mine');
  const prices = useApi('/prices/today');
  const catalog = useCatalog();
  const [params, setParams] = useSearchParams();
  const [editing, setEditing] = useState(params.get('new') ? 'new' : null); // 'new' | listing id | null
  const [form, setForm] = useState(EMPTY);
  const [removing, setRemoving] = useState(null);
  const saver = useAction();
  const remover = useAction();
  const formRef = useRef(null);
  const { update, busy } = useQuickUpdate(mine.reload);

  const listings = mine.data ?? [];
  const current = typeof editing === 'number' ? listings.find((l) => l.id === editing) : null;
  const isNew = editing === 'new';
  const listedIds = new Set(listings.map((l) => l.produceId));
  const avg = (prices.data ?? []).find((p) => String(p.produceId) === String(form.produceId))?.avgPrice;

  useEffect(() => {
    if (editing != null) formRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }, [editing]);

  function startNew() {
    setEditing('new');
    setForm(EMPTY);
    saver.setFieldErrors({});
  }

  function startEdit(l) {
    setEditing(l.id);
    setForm(fromListing(l));
    saver.setFieldErrors({});
  }

  function close() {
    setEditing(null);
    saver.setFieldErrors({});
    if (params.get('new')) setParams({}, { replace: true });
  }

  const set = (name) => (value) => {
    setForm((f) => ({ ...f, [name]: value }));
    saver.clearFieldError(name);
  };

  async function save(e) {
    e.preventDefault();
    const problems = check(form, isNew);
    if (Object.keys(problems).length) {
      saver.setFieldErrors(problems);
      return;
    }
    const body = {
      gradeNote: form.gradeNote.trim() || null,
      pricePerKg: form.pricePerKg,
      qtyKg: form.qtyKg,
      minOrderKg: form.minOrderKg,
    };
    const name = catalog.byId.get(Number(form.produceId))?.name ?? 'Listing';
    const res = isNew
      ? await saver.run(() => api('/listings', { method: 'POST', body: { ...body, produceId: Number(form.produceId) } }), `${name} is listed. Buyers can see it now`)
      : await saver.run(() => api(`/listings/${editing}`, { method: 'PUT', body }), `${name} updated`);
    if (res.ok) {
      close();
      mine.reload();
    }
  }

  async function remove() {
    const res = await remover.run(() => api(`/listings/${removing.id}`, { method: 'DELETE' }), `${removing.produceName} removed from today's listings`);
    setRemoving(null);
    if (res.ok) {
      close();
      mine.reload();
    }
  }

  const available = listings.filter((l) => l.status === 'AVAILABLE').length;
  const produceOptions = catalog.list
    .filter((p) => !listedIds.has(p.id))
    .map((p) => ({ value: String(p.id), label: p.name }));

  return (
    <div className="page">
      <PageHeader title="My listings" subtitle="Add your produce, keep prices fresh, and mark items sold out.">
        <button type="button" className="btn" onClick={startNew}>
          <Icon name="plus" />
          New listing
        </button>
      </PageHeader>

      <div className="layout-side">
        <section className="card" aria-labelledby="all-listings">
          <div className="card-head">
            <h2 id="all-listings">Today&apos;s listings</h2>
            {mine.data && (
              <span className="small muted">
                {available} of {listings.length} available
              </span>
            )}
          </div>
          {mine.loading && !mine.data && <LoadingState />}
          {mine.error && !mine.data && <ErrorState error={mine.error} onRetry={mine.reload} />}
          {mine.data && listings.length === 0 && (
            <EmptyState
              title="Nothing listed today"
              action={
                <button type="button" className="btn" onClick={startNew}>
                  Add a listing
                </button>
              }
            >
              Listings last for one market day. Add what you have for sale today.
            </EmptyState>
          )}
          {listings.length > 0 && (
            <DataTable
              caption="Today's listings"
              rows={listings}
              rowProps={(l) => ({ className: l.id === editing ? 'row-editing' : undefined })}
              columns={[
                {
                  key: 'produce',
                  label: 'Produce',
                  render: (l) => (
                    <span className="produce-name">
                      <ProduceIcon icon={l.icon} size={36} />
                      <span>
                        <b>{l.produceName}</b>
                        <span>{l.gradeNote || 'No grade given'}</span>
                      </span>
                    </span>
                  ),
                },
                {
                  key: 'stock',
                  label: 'Stock',
                  num: true,
                  render: (l) => formatKg(l.qtyKg),
                },
                { key: 'price', label: 'Price / kg', num: true, render: (l) => formatRs(l.pricePerKg) },
                { key: 'status', label: 'Status', render: (l) => <StatusPill status={l.status} /> },
                {
                  key: 'actions',
                  label: 'Actions',
                  render: (l) => (
                    <span className="quick">
                      <button type="button" className="btn ghost small" onClick={() => startEdit(l)}>
                        Edit
                      </button>
                      {l.status === 'SOLD_OUT' ? (
                        <button type="button" className="btn soft small" disabled={busy != null} onClick={() => update(l.id, 'available', l.produceName)}>
                          Mark available
                        </button>
                      ) : (
                        <button type="button" className="btn grey small" disabled={busy != null} onClick={() => update(l.id, 'sold-out', l.produceName)}>
                          Mark sold out
                        </button>
                      )}
                    </span>
                  ),
                },
              ]}
            />
          )}
        </section>

        <aside ref={formRef} className="listing-form side-sticky">
          {editing == null ? (
            <section className="card stack" style={{ '--gap': '10px' }}>
              <h2>Add or change a listing</h2>
              <p className="muted">Tap “New listing”, or “Edit” on a row. Changes show to buyers straight away.</p>
            </section>
          ) : (
            <form className="card stack" style={{ '--gap': '14px' }} onSubmit={save} noValidate aria-labelledby="form-title">
              <div>
                <h2 id="form-title">{isNew ? 'New listing' : `Edit ${current?.produceName ?? 'listing'}`}</h2>
                <p className="small muted">{isNew ? 'For today’s market only.' : 'Changes show to buyers straight away.'}</p>
              </div>
              {isNew ? (
                <SelectField
                  label="Produce"
                  value={form.produceId}
                  onChange={set('produceId')}
                  error={saver.fieldErrors.produceId}
                  placeholder={produceOptions.length ? 'Choose produce' : 'Everything is listed already'}
                  options={produceOptions}
                />
              ) : (
                <div className="field">
                  <span className="field-label">Produce</span>
                  <span className="produce-name">
                    <ProduceIcon icon={current?.icon} size={32} />
                    <b>{current?.produceName}</b>
                  </span>
                </div>
              )}
              <TextField label="Grade or note (optional)" value={form.gradeNote} onChange={set('gradeNote')} error={saver.fieldErrors.gradeNote} placeholder="e.g. Firm, grade A" maxLength={120} />
              <NumberField
                label="Price per kg"
                unit="Rs"
                min={0}
                step={0.01}
                value={form.pricePerKg}
                onChange={set('pricePerKg')}
                error={saver.fieldErrors.pricePerKg}
                hint={form.produceId ? (avg != null ? `Market avg today: ${formatRs(avg)}` : 'No market average yet today') : undefined}
              />
              <div className="form-grid">
                <NumberField label="Stock" unit="kg" min={1} value={form.qtyKg} onChange={set('qtyKg')} error={saver.fieldErrors.qtyKg} />
                <NumberField label="Minimum order" unit="kg" min={1} value={form.minOrderKg} onChange={set('minOrderKg')} error={saver.fieldErrors.minOrderKg} />
              </div>
              <div className="row">
                <button type="button" className="btn ghost grow" onClick={close} disabled={saver.busy}>
                  Cancel
                </button>
                <button type="submit" className="btn grow" disabled={saver.busy}>
                  {saver.busy ? 'Saving…' : isNew ? 'Add listing' : 'Save changes'}
                </button>
              </div>
              {!isNew && current && (
                <button type="button" className="link-btn" style={{ color: 'var(--red)', alignSelf: 'flex-start' }} onClick={() => setRemoving(current)}>
                  Remove this listing
                </button>
              )}
            </form>
          )}
        </aside>
      </div>

      <BottomSheet
        open={removing != null}
        title={`Remove ${removing?.produceName ?? 'listing'}?`}
        onClose={() => setRemoving(null)}
        footer={
          <>
            <button type="button" className="btn ghost" onClick={() => setRemoving(null)} disabled={remover.busy}>
              Keep it
            </button>
            <button type="button" className="btn danger" onClick={remove} disabled={remover.busy}>
              {remover.busy ? 'Removing…' : 'Remove'}
            </button>
          </>
        }
      >
        <p>Buyers will no longer see it today. To hide it only for now, use “Mark sold out” instead.</p>
      </BottomSheet>
    </div>
  );
}
