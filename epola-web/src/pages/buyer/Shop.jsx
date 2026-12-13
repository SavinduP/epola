import { useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext.jsx';
import { useBasket } from '../../basket/BasketContext.jsx';
import { PageHeader, StepBar } from '../../components/Bits.jsx';
import Icon from '../../components/Icon.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { ErrorState, LoadingState } from '../../components/States.jsx';
import { useToast } from '../../components/Toast.jsx';
import useApi from '../../hooks/useApi.js';
import useCatalog from '../../hooks/useCatalog.js';
import { formatKg, formatRs } from '../../utils/format.js';
import './buyer.css';

export const DEFAULT_KG = 10;


export default function Shop() {
  const { user } = useAuth();
  const basket = useBasket();
  const toast = useToast();
  const navigate = useNavigate();
  const catalog = useCatalog();
  const prices = useApi('/prices/today');
  const last = useApi('/match/last');
  const [query, setQuery] = useState('');

  const priceById = useMemo(() => new Map((prices.data ?? []).map((p) => [p.produceId, p])), [prices.data]);
  const shown = useMemo(() => {
    const q = query.trim().toLowerCase();
    return catalog.list.filter((p) => !q || p.name.toLowerCase().includes(q));
  }, [catalog.list, query]);

  const firstName = (user.name || '').split(' ')[0];
  const lastBasket = last.data?.items?.length ? last.data : null;

  function toggle(p) {
    if (basket.has(p.id)) {
      basket.remove(p.id);
      return;
    }
    if (!basket.add(p.id, DEFAULT_KG)) toast.error(`A basket can have at most ${basket.maxItems} items`);
  }

  function repeatLast() {
    basket.replace(lastBasket.items, lastBasket.budget);
    toast.success('Your last basket is back');
    navigate('/buyer/basket');
  }

  const lastSummary = lastBasket
    ? lastBasket.items
        .map((i) => `${catalog.byId.get(i.produceId)?.name ?? 'Item'} ${formatKg(i.kg)}`)
        .join(' · ')
    : '';

  return (
    <div className="page has-sticky-action">
      <PageHeader title={`Hi ${firstName}, pick what you need`} subtitle="Tap the items, then we find the best stalls for you." />
      <StepBar current={1} />

      <div className="shop-tools">
        <div className="search-input grow">
          <Icon name="shop" size={18} />
          <label className="sr-only" htmlFor="shop-search">
            Search produce
          </label>
          <input
            id="shop-search"
            className="input"
            type="search"
            placeholder="Search tomato, carrot…"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
        {lastBasket && (
          <button type="button" className="chip sun" onClick={repeatLast} title={lastSummary}>
            <Icon name="basket" size={16} />
            Repeat last basket
            <span className="count">({lastBasket.items.length} items)</span>
          </button>
        )}
      </div>

      {prices.error && !prices.data && (
        <p className="notice" role="status">
          <Icon name="alert" />
          Today&apos;s prices are unavailable right now. You can still pick items.
        </p>
      )}

      {!catalog.loaded && !catalog.error && <LoadingState label="Loading produce…" />}
      {catalog.error && <ErrorState error={catalog.error} onRetry={() => window.location.reload()} />}

      {catalog.loaded && shown.length === 0 && (
        <p className="muted center">No produce matches “{query}”.</p>
      )}

      <div className="produce-grid">
        {shown.map((p) => {
          const price = priceById.get(p.id);
          const picked = basket.has(p.id);
          return (
            <button
              key={p.id}
              type="button"
              className={`produce-tile${picked ? ' on' : ''}${price ? '' : ' none-today'}`}
              aria-pressed={picked}
              onClick={() => toggle(p)}
            >
              <span className="produce-tile-check" aria-hidden="true">
                {picked && <Icon name="check" size={16} strokeWidth={3} />}
              </span>
              <ProduceIcon icon={p.icon} size={56} />
              <b>{p.name}</b>
              {price ? (
                <>
                  <span>
                    from <strong>{formatRs(price.minPrice)}</strong> / kg
                  </span>
                  <span className="small muted">
                    {price.sellerCount} seller{price.sellerCount === 1 ? '' : 's'} today
                  </span>
                </>
              ) : (
                <span className="small muted">{prices.loading ? 'Loading price…' : 'No sellers yet today'}</span>
              )}
            </button>
          );
        })}
      </div>

      <div className="action-bar sticky shop-next">
        <span className="grow strong" aria-live="polite">
          {basket.count === 0
            ? 'Nothing picked yet'
            : `${basket.count} item${basket.count === 1 ? '' : 's'} picked`}
        </span>
        <Link to="/buyer/find" className="btn ghost">
          Browse all listings
        </Link>
        <button type="button" className="btn" disabled={basket.count === 0} onClick={() => navigate('/buyer/basket')}>
          Next: set quantities
          <Icon name="chevron" />
        </button>
      </div>
    </div>
  );
}
