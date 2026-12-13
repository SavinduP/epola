import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useBasket } from '../../basket/BasketContext.jsx';
import { PhoneLink } from '../../components/Bits.jsx';
import DataTable from '../../components/DataTable.jsx';
import Icon from '../../components/Icon.jsx';
import KgStepper from '../../components/KgStepper.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { ErrorState, LoadingState } from '../../components/States.jsx';
import StatusPill from '../../components/StatusPill.jsx';
import { useToast } from '../../components/Toast.jsx';
import useApi from '../../hooks/useApi.js';
import { formatKg, formatRs, timeAgo } from '../../utils/format.js';
import './buyer.css';

function VsAverage({ price, avg }) {
  if (avg == null) return null;
  const diff = Math.round(Number(price) - Number(avg));
  if (diff === 0) return <span className="vs-avg">Same as today&apos;s average</span>;
  return (
    <span className={`vs-avg${diff > 0 ? ' above' : ''}`}>
      {formatRs(Math.abs(diff))} {diff > 0 ? 'above' : 'below'} today&apos;s average
    </span>
  );
}

export function SellerCard({ seller, children }) {
  if (!seller) return null;
  const type = seller.type === 'FARMER' ? 'Farmer' : 'Stallholder';
  return (
    <section className="card stack" style={{ '--gap': '14px' }} aria-label="Seller">
      <div className="seller-card-head">
        <span className="avatar-lg">{seller.displayName.charAt(0)}</span>
        <div className="grow">
          <b className="strong">{seller.displayName}</b>
          <p className="small muted">{type}</p>
        </div>
      </div>
      <dl className="kv">
        <dt>{seller.stallCode ? 'Stall' : 'Where'}</dt>
        <dd>{seller.locationLabel}</dd>
        <dt>Phone</dt>
        <dd style={{ display: 'flex', justifyContent: 'flex-end' }}>
          <PhoneLink phone={seller.phone} />
        </dd>
      </dl>
      {children}
    </section>
  );
}


export default function ListingDetails() {
  const { id } = useParams();
  const basket = useBasket();
  const toast = useToast();
  const listing = useApi(`/listings/${id}`);
  const l = listing.data;
  const prices = useApi('/prices/today');
  const seller = useApi(l ? `/sellers/${l.sellerId}` : null);
  const others = useApi(l ? `/listings?produceId=${l.produceId}&availableOnly=false&sort=price` : null);
  const [kg, setKg] = useState(null);

  useEffect(() => {
    if (l) setKg(Math.min(Math.max(l.minOrderKg, Math.min(l.qtyKg, 50)), Math.max(l.qtyKg, l.minOrderKg)));
  }, [l]);

  if (!l && listing.loading) return <LoadingState label="Loading listing…" />;
  if (!l) {
    return (
      <div className="page">
        <ErrorState
          error={listing.error}
          title={listing.error?.status === 404 ? 'This listing is not here any more' : undefined}
          onRetry={listing.error?.status === 404 ? undefined : listing.reload}
        />
        <Link to="/buyer/find" className="btn ghost" style={{ alignSelf: 'center' }}>
          Back to Find produce
        </Link>
      </div>
    );
  }

  const avg = prices.data?.find((p) => p.produceId === l.produceId)?.avgPrice;
  const qty = kg ?? l.minOrderKg;
  const total = qty * Number(l.pricePerKg);
  let blocked = null;
  if (l.status === 'SOLD_OUT') blocked = 'This listing is sold out.';
  else if (l.qtyKg < l.minOrderKg) blocked = `Only ${formatKg(l.qtyKg)} is left, less than the minimum order of ${formatKg(l.minOrderKg)}.`;

  function addToBasket() {
    if (basket.add(l.produceId, qty)) toast.success(`${l.produceName} ${formatKg(qty)} is in your basket`);
    else toast.error(`A basket can have at most ${basket.maxItems} items`);
  }

  const otherRows = (others.data ?? []).filter((o) => o.id !== l.id);

  return (
    <div className="page has-sticky-action">
      <Link to="/buyer/find" className="back-link">
        <Icon name="back" size={18} />
        Back to Find produce
      </Link>
      <div className="layout-side">
        <div className="stack">
          <section className="listing-hero">
            <div className="listing-hero-art">
              <ProduceIcon icon={l.icon} size={112} />
            </div>
            <div className="stack" style={{ '--gap': '6px' }}>
              <div className="row" style={{ '--gap': '6px' }}>
                <StatusPill status={l.status} />
                <span className="pill" style={{ background: 'var(--code)', color: 'var(--muted)' }}>
                  {l.category === 'FRUITS' ? 'Fruits' : 'Vegetables'}
                </span>
              </div>
              <h1>
                {l.produceName}
                {l.gradeNote ? ` · ${l.gradeNote}` : ''}
              </h1>
              <div className="row">
                <span>
                  <span className="big-price">{formatRs(l.pricePerKg)}</span> <span className="muted">per kg</span>
                </span>
                <VsAverage price={l.pricePerKg} avg={avg} />
              </div>
              <p className="small muted">Updated {timeAgo(l.updatedAt)} by the seller</p>
            </div>
          </section>

          <div className="facts">
            <div className="fact">
              <span>In stock</span>
              <b>{formatKg(l.qtyKg)}</b>
            </div>
            <div className="fact">
              <span>Minimum order</span>
              <b>{formatKg(l.minOrderKg)}</b>
            </div>
            <div className="fact">
              <span>Today&apos;s average</span>
              <b>{avg != null ? formatRs(avg) : '–'}</b>
            </div>
          </div>

          {seller.data?.about && (
            <section className="card">
              <h2>About the seller</h2>
              <p style={{ marginTop: 8 }}>{seller.data.about}</p>
            </section>
          )}

          <section className="card">
            <div className="card-head">
              <h2>Other sellers with {l.produceName.toLowerCase()}</h2>
            </div>
            {others.loading && !others.data && <LoadingState />}
            {others.data && otherRows.length === 0 && <p className="muted">No other seller has {l.produceName.toLowerCase()} today.</p>}
            {otherRows.length > 0 && (
              <DataTable
                caption={`Other sellers with ${l.produceName}`}
                rows={otherRows}
                columns={[
                  { key: 'stall', label: 'Stall', render: (o) => (o.stallCode ? <span className="stall-code">{o.stallCode}</span> : '–') },
                  { key: 'seller', label: 'Seller', render: (o) => <Link to={`/buyer/listings/${o.id}`}>{o.sellerName}</Link> },
                  { key: 'stock', label: 'In stock', num: true, render: (o) => formatKg(o.qtyKg) },
                  { key: 'price', label: 'Price / kg', num: true, render: (o) => <b>{formatRs(o.pricePerKg)}</b> },
                  { key: 'status', label: 'Status', render: (o) => <StatusPill status={o.status} /> },
                ]}
              />
            )}
          </section>
        </div>

        <aside className="stack side-sticky">
          <section className="card stack buy-panel" style={{ '--gap': '12px' }} aria-labelledby="buy-title">
            <h2 id="buy-title">How much do you need?</h2>
            {blocked ? (
              <p className="notice">{blocked}</p>
            ) : (
              <>
                <KgStepper
                  label={<span className="sr-only">Quantity</span>}
                  size="large"
                  value={qty}
                  min={l.minOrderKg}
                  max={l.qtyKg}
                  step={l.minOrderKg >= 10 ? 10 : 5}
                  onChange={setKg}
                  minReason={`${l.sellerName}'s minimum order is ${formatKg(l.minOrderKg)}`}
                  maxReason={`Only ${formatKg(l.qtyKg)} is left at this ${l.stallCode ? 'stall' : 'seller'}`}
                />
                <div className="total-row">
                  <span className="muted">Estimated total</span>
                  <b className="num">{formatRs(total)}</b>
                </div>
              </>
            )}
            <div className="action-bar sticky">
              <button type="button" className="btn sun" disabled={!!blocked} onClick={addToBasket}>
                Add to basket
              </button>
            </div>
            <p className="small muted">
              You pay the seller at the stall. Stock is not kept for you, so call ahead for a large order.
            </p>
          </section>

          <SellerCard seller={seller.data}>
            <Link to={`/buyer/sellers/${l.sellerId}`} className="btn ghost small block">
              View stall profile
            </Link>
          </SellerCard>
        </aside>
      </div>

    </div>
  );
}
