import { useEffect, useMemo, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api/client.js';
import { useBasket } from '../../basket/BasketContext.jsx';
import { PageHeader, StepBar } from '../../components/Bits.jsx';
import DataTable from '../../components/DataTable.jsx';
import { NumberField } from '../../components/Fields.jsx';
import Icon from '../../components/Icon.jsx';
import KgStepper from '../../components/KgStepper.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { EmptyState, LoadingState } from '../../components/States.jsx';
import useAction from '../../hooks/useAction.js';
import useCatalog from '../../hooks/useCatalog.js';
import { formatKg, formatRs, timeAgo } from '../../utils/format.js';
import './buyer.css';

const ORDER = ['LOWEST_TOTAL', 'FEWEST_STALLS', 'ONE_STOP'];


function sameLines(a, b) {
  if (!a?.possible || !b?.possible || a.lines.length !== b.lines.length) return false;
  const key = (o) =>
    o.lines
      .map((l) => `${l.listingId}:${l.kg}`)
      .sort()
      .join(',');
  return key(a) === key(b);
}


function sameAsLabel(option, byType) {
  if (option.type === 'FEWEST_STALLS') {
    if (sameLines(option, byType.ONE_STOP)) return 'Same as One stop';
    if (sameLines(option, byType.LOWEST_TOTAL)) return 'Same as Lowest total';
  }
  if (option.type === 'ONE_STOP' && sameLines(option, byType.LOWEST_TOTAL)) return 'Same as Lowest total';
  return null;
}

function budgetText(o) {
  if (o.budgetDifference == null) return null;
  const diff = Number(o.budgetDifference);
  if (diff === 0) return 'Exactly on budget';
  return diff > 0 ? `${formatRs(diff)} under budget` : `${formatRs(-diff)} over budget`;
}

function OptionCard({ option, selected, sameAs, onPick }) {
  if (!option.possible) {
    return (
      <button type="button" className="option-card" disabled aria-pressed={false}>
        <span className="option-badge">{option.label}</span>
        <span className="strong">Not possible today</span>
        <span className="small muted">{option.reason}</span>
      </button>
    );
  }
  const budget = budgetText(option);
  return (
    <button type="button" className="option-card" aria-pressed={selected} onClick={onPick}>
      <span className="row" style={{ '--gap': '6px' }}>
        <span className="option-badge">{option.label}</span>
        {sameAs && <span className="pill" style={{ background: 'var(--tint)', color: 'var(--green)' }}>{sameAs}</span>}
      </span>
      <span className="option-total">{formatRs(option.total)}</span>
      <span className="small">
        <b>
          {option.stallCount} stall{option.stallCount === 1 ? '' : 's'}
        </b>
        {budget && (
          <span className={option.withinBudget ? 'price-down' : 'price-up'} style={{ marginLeft: 8 }}>
            {budget}
          </span>
        )}
      </span>
      <span className="option-route">
        {option.stallCount === 1 ? `Everything at ${option.route[0]}` : option.route.join(' → ')}
      </span>
    </button>
  );
}


export default function Basket() {
  const basket = useBasket();
  const catalog = useCatalog();
  const matcher = useAction();
  const [result, setResult] = useState(null);
  const [matchedKey, setMatchedKey] = useState(null);
  const [selected, setSelected] = useState(null);
  const autoRan = useRef(false);

  const basketKey = JSON.stringify({ items: basket.items, budget: basket.budget });
  const stale = result != null && matchedKey !== basketKey;

  async function findOptions() {
    if (basket.budget != null && basket.budget <= 0) {
      matcher.setFieldErrors({ budget: 'Budget must be more than Rs 0' });
      return;
    }
    const keyAtStart = basketKey;
    const res = await matcher.run(() =>
      api('/match', { method: 'POST', body: { items: basket.items, budget: basket.budget || null } }),
    );
    if (!res.ok) return;
    setResult(res.result);
    setMatchedKey(keyAtStart);
    const first = res.result.options.find((o) => o.possible);
    setSelected(first?.type ?? null);
  }


  useEffect(() => {
    if (autoRan.current || basket.count === 0) return;
    autoRan.current = true;
    findOptions();

  }, []);

  const byType = useMemo(() => Object.fromEntries((result?.options ?? []).map((o) => [o.type, o])), [result]);
  const options = ORDER.map((t) => byType[t]).filter(Boolean);
  const chosen = selected ? byType[selected] : null;

  if (basket.count === 0) {
    return (
      <div className="page">
        <PageHeader title="My basket" subtitle="Dambulla Economic Centre · today" />
        <StepBar current={2} />
        <div className="card">
          <EmptyState
            title="Your basket is empty"
            action={
              <Link to="/buyer" className="btn">
                Pick items
              </Link>
            }
          >
            Tap the items you need on the Shop page, then come back to set the kg.
          </EmptyState>
        </div>
      </div>
    );
  }

  const summary = basket.items
    .map((i) => `${catalog.byId.get(i.produceId)?.name ?? 'Item'} ${formatKg(i.kg)}`)
    .join(' · ');

  return (
    <div className="page">
      <StepBar current={result && !stale ? 3 : 2} />
      <div className="layout-side left">
        {/* ---------- basket ---------- */}
        <section className="card side-sticky" aria-labelledby="basket-title">
          <div className="card-head" style={{ marginBottom: 4 }}>
            <div>
              <h2 id="basket-title">My basket</h2>
              <p className="small muted">Dambulla Economic Centre · today</p>
            </div>
            <button type="button" className="link-btn small" onClick={basket.clear}>
              Clear
            </button>
          </div>
          {basket.items.map((item) => {
            const p = catalog.byId.get(item.produceId);
            return (
              <div className="basket-line" key={item.produceId}>
                <div className="produce-name">
                  <ProduceIcon icon={p?.icon} size={36} />
                  <b>{p?.name ?? 'Loading…'}</b>
                </div>
                <KgStepper
                  label={<span className="sr-only">Kg of {p?.name}</span>}
                  value={item.kg}
                  min={1}
                  max={100000}
                  step={5}
                  onChange={(kg) => basket.setKg(item.produceId, kg)}
                />
                <button
                  type="button"
                  className="basket-remove"
                  aria-label={`Remove ${p?.name ?? 'item'}`}
                  onClick={() => basket.remove(item.produceId)}
                >
                  <Icon name="close" size={18} />
                </button>
              </div>
            );
          })}
          <Link to="/buyer" className="btn ghost small block" style={{ margin: '14px 0' }}>
            <Icon name="plus" size={16} />
            Add item
          </Link>
          <NumberField
            label="Budget (optional)"
            unit="Rs"
            min={1}
            value={basket.budget}
            onChange={(v) => {
              basket.setBudget(v);
              matcher.clearFieldError('budget');
            }}
            error={matcher.fieldErrors.budget}
            hint="We show how far each option is from it."
          />
          <button type="button" className="btn block" style={{ marginTop: 16 }} onClick={findOptions} disabled={matcher.busy}>
            {matcher.busy ? 'Finding stalls…' : result ? 'Find best options again' : 'Find best options'}
          </button>
        </section>


        <section className="stack" aria-labelledby="options-title" aria-busy={matcher.busy}>
          {!result && matcher.busy && <LoadingState label="Comparing stalls…" />}
          {!result && !matcher.busy && (
            <div className="card">
              <EmptyState title="Set the kg, then find the best options">
                We compare every live stall and show you three ways to buy your basket.
              </EmptyState>
            </div>
          )}

          {result && (
            <>
              <div className="page-header" style={{ alignItems: 'flex-start' }}>
                <div className="stack" style={{ '--gap': '4px' }}>
                  <h1 id="options-title">
                    {options.filter((o) => o.possible).length === 0
                      ? 'No way to buy this basket today'
                      : 'Ways to buy your basket'}
                  </h1>
                  <p className="muted">
                    {summary} — from {result.stallsConsidered} live stall{result.stallsConsidered === 1 ? '' : 's'}
                  </p>
                </div>
                <span className="small muted">Prices are seller-reported · checked {timeAgo(result.generatedAt)}</span>
              </div>

              {stale && (
                <p className="notice" role="status">
                  <Icon name="alert" />
                  <span className="grow">Your basket changed. Find the best options again to see the right stalls.</span>
                  <button type="button" className="btn small" onClick={findOptions} disabled={matcher.busy}>
                    Update options
                  </button>
                </p>
              )}

              <div className={`option-grid${stale ? ' dimmed' : ''}`}>
                {options.map((o) => (
                  <OptionCard
                    key={o.type}
                    option={o}
                    selected={selected === o.type}
                    sameAs={sameAsLabel(o, byType)}
                    onPick={() => setSelected(o.type)}
                  />
                ))}
              </div>

              {result.unavailable.length > 0 && (
                <div className="notice" role="status">
                  <Icon name="alert" />
                  <div>
                    <b>Not available today</b>
                    <ul className="unavailable-list">
                      {result.unavailable.map((u) => (
                        <li key={u.produceId}>
                          {u.produceName} {formatKg(u.kg)} — {u.reason}
                        </li>
                      ))}
                    </ul>
                  </div>
                </div>
              )}

              {chosen && (
                <div className={`card${stale ? ' dimmed' : ''}`}>
                  <div className="card-head">
                    <h2>Breakdown · {chosen.label}</h2>
                    <span className="small muted">Visit the stalls in this order and pay each seller there.</span>
                  </div>
                  <DataTable
                    caption={`Breakdown for ${chosen.label}`}
                    rowKey="listingId"
                    rows={chosen.lines}
                    columns={[
                      { key: 'stall', label: 'Stall', render: (l) => (l.stallCode ? <span className="stall-code">{l.stallCode}</span> : <span className="small muted">{l.locationLabel}</span>) },
                      { key: 'seller', label: 'Seller', render: (l) => <Link to={`/buyer/sellers/${l.sellerId}`}>{l.sellerName}</Link> },
                      { key: 'item', label: 'Item', render: (l) => l.produceName },
                      { key: 'kg', label: 'Quantity', num: true, render: (l) => formatKg(l.kg) },
                      { key: 'price', label: 'Price / kg', num: true, render: (l) => formatRs(l.pricePerKg) },
                      { key: 'updated', label: 'Updated', render: (l) => timeAgo(l.updatedAt) },
                      { key: 'amount', label: 'Amount', num: true, render: (l) => <b>{formatRs(l.amount)}</b> },
                    ]}
                  />
                  <div className="row" style={{ justifyContent: 'space-between', paddingTop: 12 }}>
                    <span className="strong">Total</span>
                    <span className="strong num" style={{ fontSize: 22 }}>
                      {formatRs(chosen.total)}
                    </span>
                  </div>
                </div>
              )}
            </>
          )}
        </section>
      </div>

    </div>
  );
}
