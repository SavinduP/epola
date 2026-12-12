import { useState } from 'react';
import { PageHeader, PhoneLink, StepBar } from '../components/Bits.jsx';
import BottomSheet from '../components/BottomSheet.jsx';
import DataTable from '../components/DataTable.jsx';
import { NumberField, SelectField, TextField } from '../components/Fields.jsx';
import KgStepper from '../components/KgStepper.jsx';
import ProduceIcon, { PRODUCE_ICON_KEYS } from '../components/ProduceIcon.jsx';
import { EmptyState, ErrorState, LoadingState } from '../components/States.jsx';
import StatusPill from '../components/StatusPill.jsx';
import { useToast } from '../components/Toast.jsx';
import { formatKg, formatRs } from '../utils/format.js';


export default function UiGallery() {
  const toast = useToast();
  const [kg, setKg] = useState(20);
  const [price, setPrice] = useState(190);
  const [sheet, setSheet] = useState(false);

  const rows = [
    { id: 1, stall: 'A-08', seller: 'Kamal Farm', qty: 250, price: 180, status: 'AVAILABLE' },
    { id: 2, stall: 'B-12', seller: 'Sunil Perera', qty: 400, price: 190, status: 'AVAILABLE' },
    { id: 3, stall: 'C-03', seller: 'Chamari Silva', qty: 0, price: 200, status: 'SOLD_OUT' },
    { id: 4, stall: 'D-02', seller: 'Dinesh Kumara', qty: 60, price: 205, status: 'SOLD_OUT' },
  ];

  return (
    <div className="page" style={{ maxWidth: 1100 }}>
      <PageHeader title="ePola UI parts" subtitle="Shared components for Phase 5 pages (development only)." />

      <section className="card stack" aria-labelledby="g-icons">
        <h2 id="g-icons">Produce icons (G3)</h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(96px, 1fr))', gap: 12 }}>
          {PRODUCE_ICON_KEYS.map((k) => (
            <div key={k} className="stack" style={{ '--gap': '4px', alignItems: 'center' }}>
              <ProduceIcon icon={k} size={64} />
              <span className="small">{k}</span>
            </div>
          ))}
        </div>
      </section>

      <section className="card stack" aria-labelledby="g-buttons">
        <h2 id="g-buttons">Buttons and status</h2>
        <div className="row">
          <button type="button" className="btn">Find best options</button>
          <button type="button" className="btn ghost">View details</button>
          <button type="button" className="btn sun">Add to basket</button>
          <button type="button" className="btn danger small">Remove</button>
          <button type="button" className="btn" disabled>Busy…</button>
        </div>
        <div className="row">
          {['AVAILABLE', 'SOLD_OUT'].map((s) => (
            <StatusPill key={s} status={s} />
          ))}
        </div>
        <StepBar current={2} />
        <PhoneLink phone="0712000003" />
      </section>

      <section className="card stack" aria-labelledby="g-fields">
        <h2 id="g-fields">Fields with units and errors (G4)</h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 16 }}>
          <NumberField label="Price per kg" unit="Rs" value={price} onChange={setPrice} hint="Market avg today: Rs 190" />
          <NumberField label="Quantity" unit="kg" value={0} onChange={() => {}} error="Quantity must be at least 1 kg" />
          <TextField label="Phone" value="12345" onChange={() => {}} error="Phone must look like 07XXXXXXXX" />
          <SelectField
            label="Produce"
            value="1"
            onChange={() => {}}
            options={[
              { value: '1', label: 'Tomato' },
              { value: '2', label: 'Carrot' },
            ]}
          />
        </div>
        <KgStepper
          label="How much do you need?"
          value={kg}
          onChange={setKg}
          min={20}
          max={250}
          step={5}
          minReason="Kamal Farm's minimum order is 20 kg"
          maxReason="Only 250 kg is free at this stall"
        />
        <p className="muted">
          {formatKg(kg)} × {formatRs(price)} = <strong>{formatRs(kg * (price ?? 0))}</strong>
        </p>
      </section>

      <section className="card stack" aria-labelledby="g-table">
        <h2 id="g-table">Table (cards on phones)</h2>
        <DataTable
          caption="Other sellers with tomato"
          rows={rows}
          columns={[
            { key: 'stall', label: 'Stall' },
            { key: 'seller', label: 'Seller' },
            { key: 'qty', label: 'In stock', num: true, render: (r) => formatKg(r.qty) },
            { key: 'price', label: 'Price / kg', num: true, render: (r) => formatRs(r.price) },
            { key: 'status', label: 'Status', render: (r) => <StatusPill status={r.status} /> },
          ]}
        />
      </section>

      <section className="card" aria-labelledby="g-states">
        <h2 id="g-states">States (G5)</h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))', gap: 12 }}>
          <LoadingState label="Loading prices…" />
          <EmptyState title="Your basket is empty" action={<button type="button" className="btn ghost">Pick items</button>}>
            Tap the items you need on the Shop page.
          </EmptyState>
          <ErrorState error={{ message: 'Prices are unavailable right now' }} onRetry={() => {}} />
          <ErrorState error={{ status: 0, message: "You're offline, try again" }} />
        </div>
      </section>

      <section className="card stack" aria-labelledby="g-feedback">
        <h2 id="g-feedback">Feedback</h2>
        <div className="action-bar sticky">
          <button type="button" className="btn ghost" onClick={() => toast.success('Added to basket')}>
            Success toast
          </button>
          <button type="button" className="btn ghost" onClick={() => toast.error('Only 40 kg of Tomato is left at stall B-12')}>
            Error toast
          </button>
          <button type="button" className="btn danger" onClick={() => setSheet(true)}>
            Open confirmation sheet
          </button>
        </div>
      </section>

      <BottomSheet
        open={sheet}
        title="Remove this listing?"
        onClose={() => setSheet(false)}
        footer={
          <>
            <button type="button" className="btn ghost" onClick={() => setSheet(false)}>
              Cancel
            </button>
            <button
              type="button"
              className="btn danger"
              onClick={() => {
                setSheet(false);
                toast.success('Tomato removed');
              }}
            >
              Remove
            </button>
          </>
        }
      >
        <p>Tomato 100 kg at {formatRs(190)} per kg leaves your list for today. Buyers will not see it any more.</p>
      </BottomSheet>
    </div>
  );
}
