import { useState } from 'react';
import { Link } from 'react-router';
import { api } from '../../api/client.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import { PageHeader } from '../../components/Bits.jsx';
import DataTable from '../../components/DataTable.jsx';
import Icon from '../../components/Icon.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { EmptyState, ErrorState, LoadingState } from '../../components/States.jsx';
import StatusPill from '../../components/StatusPill.jsx';
import { useToast } from '../../components/Toast.jsx';
import useApi from '../../hooks/useApi.js';
import useCatalog from '../../hooks/useCatalog.js';
import { formatKg, formatRs } from '../../utils/format.js';
import './seller.css';

function greeting() {
  const h = new Date().getHours();
  if (h < 12) return 'Good morning';
  if (h < 17) return 'Good afternoon';
  return 'Good evening';
}

function show(n) {
  return n == null ? '–' : n;
}

/** "Rs 5 above" / "Rs 5 below" against today's market average, as words and colour. */
export function VsMarket({ diff }) {
  if (diff == null) return <span className="muted">No average yet</span>;
  const n = Math.round(Number(diff));
  if (n === 0) return <span className="price-same">Same as average</span>;
  return n > 0 ? (
    <span className="price-up">{formatRs(n)} above</span>
  ) : (
    <span className="price-down">{formatRs(-n)} below</span>
  );
}

/**
 * Quick update for one listing: "Sold out" hides it from buyers, "Back on sale"
 * shows it again. {@code action} is 'sold-out' or 'available'.
 */
export function useQuickUpdate(onDone) {
  const toast = useToast();
  const [busy, setBusy] = useState(null);
  async function update(listingId, action, produceName) {
    setBusy(`${listingId}:${action}`);
    try {
      await api(`/listings/${listingId}/${action}`, { method: 'PATCH' });
      toast.success(action === 'sold-out' ? `${produceName} marked sold out` : `${produceName} is back on sale`);
    } catch (e) {
      toast.error(e.message);
    } finally {
      setBusy(null);
      onDone();
    }
  }
  return { update, busy };
}

/**
 * Seller dashboard (design "sdash"): the seller report from price-service
 * (built from listing and matching data in parallel), quick updates and price tips.
 */
export default function Dashboard() {
  const { user } = useAuth();
  const report = useApi('/reports/seller/today');
  const catalog = useCatalog();
  const { update, busy } = useQuickUpdate(report.reload);

  const r = report.data;
  const firstName = (user.name || '').split(' ')[0];
  const products = r?.listings?.length ?? 0;

  return (
    <div className="page">
      <PageHeader title={`${greeting()}, ${firstName}`} subtitle="Keep your stock fresh so buyers can find you.">
        <Link to="/seller/listings?new=1" className="btn">
          <Icon name="plus" />
          New listing
        </Link>
      </PageHeader>

      {report.loading && !r && <LoadingState label="Loading today's report…" />}
      {report.error && !r && <ErrorState error={report.error} onRetry={report.reload} />}

      {r && (
        <>
          {r.warnings?.map((w) => (
            <p key={w} className="notice" role="status">
              <Icon name="alert" />
              {w}. Some numbers may show “–”.
            </p>
          ))}

          <div className="stat-grid">
            <div className="stat">
              <span className="stat-label">Live listings</span>
              <span className="stat-value" style={{ color: 'var(--green)' }}>{show(r.liveListings)}</span>
              <span className="stat-sub">of {products} product{products === 1 ? '' : 's'} today</span>
            </div>
            <div className="stat">
              <span className="stat-label">Sold out</span>
              <span className="stat-value" style={{ color: 'var(--muted)' }}>{show(r.soldOut)}</span>
              <span className="stat-sub">tap “Back on sale” if you restock</span>
            </div>
            <div className="stat">
              <span className="stat-label">Shown in matches today</span>
              <span className="stat-value">{show(r.shownInMatchesToday)}</span>
              <span className="stat-sub">buyer baskets</span>
            </div>
          </div>
        </>
      )}

      <div className="layout-side">
        <section className="card" aria-labelledby="dash-listings">
          <div className="card-head">
            <h2 id="dash-listings">Listings</h2>
            <Link to="/seller/listings" className="small">
              Edit listings
            </Link>
          </div>
          {r && r.listings == null && <p className="muted">Your listings are unavailable right now.</p>}
          {r?.listings?.length === 0 && (
            <EmptyState
              title="Nothing listed today"
              action={
                <Link to="/seller/listings?new=1" className="btn">
                  Add your first listing
                </Link>
              }
            >
              Buyers only see produce you list for today.
            </EmptyState>
          )}
          {r?.listings?.length > 0 && (
            <DataTable
              caption="Today's listings"
              rowKey="listingId"
              rows={r.listings}
              columns={[
                {
                  key: 'produce',
                  label: 'Produce',
                  render: (l) => (
                    <span className="produce-name">
                      <ProduceIcon icon={catalog.byId.get(l.produceId)?.icon} size={32} />
                      <b>{l.produceName}</b>
                    </span>
                  ),
                },
                { key: 'stock', label: 'In stock', num: true, render: (l) => formatKg(l.qtyKg) },
                { key: 'price', label: 'Price / kg', num: true, render: (l) => formatRs(l.pricePerKg) },
                { key: 'vs', label: 'vs market', render: (l) => <VsMarket diff={l.diffFromAvg} /> },
                { key: 'status', label: 'Status', render: (l) => <StatusPill status={l.status} /> },
                {
                  key: 'quick',
                  label: 'Quick update',
                  render: (l) => (
                    <span className="quick">
                      {l.status === 'SOLD_OUT' ? (
                        <button type="button" className="btn soft small" disabled={busy != null} onClick={() => update(l.listingId, 'available', l.produceName)}>
                          Back on sale
                        </button>
                      ) : (
                        <button type="button" className="btn grey small" disabled={busy != null} onClick={() => update(l.listingId, 'sold-out', l.produceName)}>
                          Sold out
                        </button>
                      )}
                    </span>
                  ),
                },
              ]}
            />
          )}
        </section>

        <aside className="stack">
          {r?.tips?.length > 0 ? (
            <section className="notice stack" style={{ '--gap': '6px' }} aria-labelledby="dash-tips">
              <b id="dash-tips">Price tip</b>
              {r.tips.map((t) => (
                <p key={t}>{t}</p>
              ))}
              <Link to="/seller/prices" className="small">
                See today&apos;s prices
              </Link>
            </section>
          ) : (
            r?.listings?.length > 0 && (
              <section className="card stack" style={{ '--gap': '6px' }} aria-labelledby="dash-tips">
                <h2 id="dash-tips">Price tip</h2>
                <p className="muted">Your prices are close to today&apos;s averages. Buyers looking for the lowest total will see you.</p>
                <Link to="/seller/prices" className="small">
                  See today&apos;s prices
                </Link>
              </section>
            )
          )}
        </aside>
      </div>
    </div>
  );
}
