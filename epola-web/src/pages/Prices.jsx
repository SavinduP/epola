import { useMemo, useState } from 'react';
import { PageHeader } from '../components/Bits.jsx';
import DataTable from '../components/DataTable.jsx';
import ProduceIcon from '../components/ProduceIcon.jsx';
import { EmptyState, ErrorState, LoadingState } from '../components/States.jsx';
import useApi from '../hooks/useApi.js';
import useCatalog from '../hooks/useCatalog.js';
import { formatRs } from '../utils/format.js';
import './Prices.css';

/** Up/down as words and an arrow, not only colour. Price up is bad news for buyers (red). */
export function Change({ value, direction, suffix = '' }) {
  if (value == null) return <span className="price-same">No data</span>;
  const n = Math.abs(Number(value));
  if (direction === 'up') return <span className="price-up">▲ Up {formatRs(n)}{suffix}</span>;
  if (direction === 'down') return <span className="price-down">▼ Down {formatRs(n)}{suffix}</span>;
  return <span className="price-same">No change{suffix}</span>;
}

function dayLabel(iso, isLast) {
  const d = new Date(`${iso}T00:00:00`);
  const today = new Date();
  if (isLast && d.toDateString() === today.toDateString()) return 'Today';
  return d.toLocaleDateString('en-LK', { weekday: 'short', day: 'numeric' });
}

/** 7-day line chart with Rs on the y-axis and real dates on the x-axis. */
function TrendChart({ points, name }) {
  const W = 700;
  const H = 260;
  const pad = { l: 64, r: 20, t: 16, b: 36 };
  const values = points.map((p) => Number(p.avgPrice));
  const lo = Math.min(...values);
  const hi = Math.max(...values);
  const spread = Math.max(hi - lo, 10);
  const min = Math.floor((lo - spread * 0.25) / 5) * 5;
  const max = Math.ceil((hi + spread * 0.25) / 5) * 5;
  const x = (i) => pad.l + (points.length === 1 ? (W - pad.l - pad.r) / 2 : (i * (W - pad.l - pad.r)) / (points.length - 1));
  const y = (v) => pad.t + ((max - v) / (max - min)) * (H - pad.t - pad.b);
  const ticks = [0, 1, 2, 3].map((i) => min + ((max - min) * i) / 3);
  const line = points.map((p, i) => `${x(i)},${y(Number(p.avgPrice))}`).join(' ');
  const area = `${x(0)},${H - pad.b} ${line} ${x(points.length - 1)},${H - pad.b}`;
  const last = points.length - 1;

  return (
    <svg className="trend-chart" viewBox={`0 0 ${W} ${H}`} role="img" aria-label={`${name} average price for the last ${points.length} days`}>
      <title>
        {points.map((p, i) => `${dayLabel(p.date, i === last)}: ${formatRs(p.avgPrice)}`).join(', ')}
      </title>
      {ticks.map((t) => (
        <g key={t}>
          <line x1={pad.l} x2={W - pad.r} y1={y(t)} y2={y(t)} stroke="#E2E8DE" />
          <text x={pad.l - 10} y={y(t) + 4} textAnchor="end" className="axis">
            Rs {Math.round(t)}
          </text>
        </g>
      ))}
      <polygon points={area} fill="rgba(23,107,58,0.10)" />
      <polyline points={line} fill="none" stroke="#176B3A" strokeWidth="3" strokeLinejoin="round" strokeLinecap="round" />
      {points.map((p, i) => (
        <g key={p.date}>
          <circle
            cx={x(i)}
            cy={y(Number(p.avgPrice))}
            r={i === last ? 7 : 4}
            fill={i === last ? '#F2B705' : '#176B3A'}
            stroke="#fff"
            strokeWidth="2"
          />
          <text x={x(i)} y={H - 10} textAnchor="middle" className={`axis${i === last ? ' today' : ''}`}>
            {dayLabel(p.date, i === last)}
          </text>
        </g>
      ))}
    </svg>
  );
}

/**
 * Prices (design "prices", renamed from "Market price trends"). Today's
 * average, low and high come from price-service; the chart has Rs labels and
 * real dates. Shared by buyers and sellers.
 */
export default function Prices() {
  const today = useApi('/prices/today');
  const catalog = useCatalog();
  const [picked, setPicked] = useState(null);
  const rows = useMemo(
    () => [...(today.data ?? [])].sort((a, b) => a.produceName.localeCompare(b.produceName)),
    [today.data],
  );
  // Start on the item most sellers have today, like the design's first chip.
  const busiest = rows.reduce((best, r) => (best == null || r.sellerCount > best.sellerCount ? r : best), null);
  const current = rows.find((r) => r.produceId === picked) ?? busiest;
  const trend = useApi(current ? `/prices/${current.produceId}/trend?days=7` : null);
  const iconOf = (id) => catalog.byId.get(id)?.icon;

  if (today.loading && !today.data) return <LoadingState label="Loading prices…" />;
  if (today.error && !today.data) {
    return (
      <div className="page">
        <PageHeader title="Prices" />
        <ErrorState error={today.error} title="Prices are unavailable right now" onRetry={today.reload} />
      </div>
    );
  }
  if (rows.length === 0) {
    return (
      <div className="page">
        <PageHeader title="Prices" />
        <div className="card">
          <EmptyState title="No prices yet today">Prices appear once sellers list their produce.</EmptyState>
        </div>
      </div>
    );
  }

  const marketDate = current?.marketDate;
  const notToday = marketDate && new Date(`${marketDate}T00:00:00`).toDateString() !== new Date().toDateString();

  return (
    <div className="page">
      <PageHeader title="Prices" subtitle="Average price per kg across all ePola sellers · last 7 days">
        <span className="small muted">Prices are reported by sellers</span>
      </PageHeader>

      {notToday && (
        <p className="notice" role="status">
          No prices yet today. Showing the latest market day,{' '}
          {new Date(`${marketDate}T00:00:00`).toLocaleDateString('en-LK', { weekday: 'long', day: 'numeric', month: 'short' })}.
        </p>
      )}

      <div className="chips scroll" role="group" aria-label="Produce">
        {rows.map((r) => (
          <button
            key={r.produceId}
            type="button"
            className="chip"
            aria-pressed={current?.produceId === r.produceId}
            onClick={() => setPicked(r.produceId)}
          >
            {r.produceName}
          </button>
        ))}
      </div>

      <div className="layout-side">
        <section className="card stack" aria-labelledby="trend-title">
          <div className="price-head">
            <div className="row" style={{ '--gap': '14px' }}>
              <ProduceIcon icon={iconOf(current.produceId)} size={52} />
              <div>
                <span id="trend-title" className="small muted strong">
                  {current.produceName} · today&apos;s average
                </span>
                <div className="row" style={{ '--gap': '10px' }}>
                  <span className="big-number">{formatRs(current.avgPrice)}</span>
                  <Change value={current.weekChange} direction={current.direction} suffix=" this week" />
                </div>
              </div>
            </div>
            <dl className="price-range">
              <div>
                <dt>Lowest today</dt>
                <dd>{formatRs(current.minPrice)}</dd>
              </div>
              <div>
                <dt>Highest today</dt>
                <dd>{formatRs(current.maxPrice)}</dd>
              </div>
              <div>
                <dt>Sellers</dt>
                <dd>{current.sellerCount}</dd>
              </div>
            </dl>
          </div>
          {trend.loading && !trend.data && <LoadingState label="Loading trend…" />}
          {trend.error && !trend.data && <ErrorState error={trend.error} onRetry={trend.reload} />}
          {trend.data && trend.data.points.length > 0 && <TrendChart points={trend.data.points} name={current.produceName} />}
          {trend.data && trend.data.points.length === 0 && <p className="muted">No price history yet.</p>}
          <p className="small muted">Yellow dot is the latest day. ▲ means the price went up, ▼ means it went down.</p>
        </section>

        <section className="card" aria-labelledby="today-title">
          <h2 id="today-title" style={{ marginBottom: 10 }}>
            Today&apos;s averages
          </h2>
          <DataTable
            caption="Today's average price per kg"
            rowKey="produceId"
            rows={rows}
            rowProps={(r) => ({
              className: r.produceId === current.produceId ? 'row-on' : undefined,
              onClick: () => setPicked(r.produceId),
              style: { cursor: 'pointer' },
            })}
            columns={[
              { key: 'name', label: 'Produce', render: (r) => r.produceName },
              { key: 'avg', label: 'Rs / kg', num: true, render: (r) => <b>{formatRs(r.avgPrice)}</b> },
              { key: 'week', label: '7 days', num: true, render: (r) => <Change value={r.weekChange} direction={r.direction} /> },
            ]}
          />
        </section>
      </div>
    </div>
  );
}
