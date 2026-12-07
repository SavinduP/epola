import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useBasket } from '../../basket/BasketContext.jsx';
import { PageHeader } from '../../components/Bits.jsx';
import { NumberField, SelectField } from '../../components/Fields.jsx';
import Icon from '../../components/Icon.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { Loadable } from '../../components/States.jsx';
import StatusPill from '../../components/StatusPill.jsx';
import { useToast } from '../../components/Toast.jsx';
import useApi from '../../hooks/useApi.js';
import { formatKg, formatRs, timeAgo } from '../../utils/format.js';
import './buyer.css';

const CATEGORIES = [
    { value: '', label: 'All' },
    { value: 'VEGETABLES', label: 'Vegetables' },
    { value: 'FRUITS', label: 'Fruits' },
];

/** Waits until typing stops before searching, so each key press is not a request. */
function useDebounced(value, ms = 300) {
    const [v, setV] = useState(value);
    useEffect(() => {
        const t = setTimeout(() => setV(value), ms);
        return () => clearTimeout(t);
    }, [value, ms]);
    return v;
}

function ListingCard({ l }) {
    const basket = useBasket();
    const toast = useToast();
    const soldOut = l.status === 'SOLD_OUT' || l.qtyKg === 0;
    const inBasket = basket.has(l.produceId);

    function addToBasket() {
        // "+ Basket" adds the item at this seller's minimum order; kg can be changed in the basket.
        if (basket.add(l.produceId, l.minOrderKg)) toast.success(`${l.produceName} ${formatKg(l.minOrderKg)} added to your basket`);
        else toast.error(`A basket can have at most ${basket.maxItems} items`);
    }

    return (
        <article className={`listing-card${soldOut ? ' dimmed' : ''}`}>
            <div className="listing-card-top">
                <div className="produce-name">
                    <ProduceIcon icon={l.icon} size={44} />
                    <span>
            <b>{l.produceName}</b>
            <span>{l.gradeNote || 'No grade given'}</span>
          </span>
                </div>
                <StatusPill status={soldOut && l.status === 'AVAILABLE' ? 'SOLD_OUT' : l.status} />
            </div>
            <div className="listing-price">
        <span>
          <b>{formatRs(l.pricePerKg)}</b> <span className="muted">/ kg</span>
        </span>
                <span className="strong">{formatKg(l.qtyKg)} in stock</span>
            </div>
            <div className="listing-seller">
                {l.stallCode && <span className="stall-code">{l.stallCode}</span>}
                <span className="grow">{l.sellerName}</span>
                <span>{timeAgo(l.updatedAt)}</span>
            </div>
            <div className="listing-actions">
                <Link to={`/buyer/listings/${l.id}`} className="btn ghost small">
                    View details
                </Link>
                <button type="button" className="btn small" onClick={addToBasket} disabled={soldOut || inBasket}>
                    {inBasket ? (
                        <>
                            <Icon name="check" size={16} /> In basket
                        </>
                    ) : (
                        '+ Basket'
                    )}
                </button>
            </div>
        </article>
    );
}

/** Find produce (design "browse"): live listings with number filters (G4); sold-out listings are greyed. */
export default function Find() {
    const [q, setQ] = useState('');
    const [category, setCategory] = useState('');
    const [minQty, setMinQty] = useState(null);
    const [maxPrice, setMaxPrice] = useState(null);
    const [sort, setSort] = useState('price');
    const [availableOnly, setAvailableOnly] = useState(true);
    const query = useDebounced(q);
    const min = useDebounced(minQty);
    const max = useDebounced(maxPrice);

    const params = new URLSearchParams();
    if (query.trim()) params.set('q', query.trim());
    if (category) params.set('category', category);
    if (min > 0) params.set('minQty', String(min));
    if (max > 0) params.set('maxPrice', String(max));
    params.set('sort', sort);
    params.set('availableOnly', String(availableOnly));
    const result = useApi(`/listings?${params}`);

    const clearFilters = () => {
        setQ('');
        setCategory('');
        setMinQty(null);
        setMaxPrice(null);
        setAvailableOnly(true);
    };

    return (
        <div className="page">
            <PageHeader title="Find produce" subtitle="Live listings from sellers at Dambulla Economic Centre">
                {result.data && (
                    <span className="pill" style={{ background: '#fff', color: 'var(--ink-strong)' }} aria-live="polite">
            {result.data.length} listing{result.data.length === 1 ? '' : 's'} shown
          </span>
                )}
            </PageHeader>

            <section className="card stack" aria-label="Filters" style={{ '--gap': '14px' }}>
                <div className="filters">
                    <div className="field">
                        <label htmlFor="find-q">Search</label>
                        <div className="search-input">
                            <Icon name="shop" size={18} />
                            <input
                                id="find-q"
                                className="input"
                                type="search"
                                placeholder="Tomato, carrot, stall number…"
                                value={q}
                                onChange={(e) => setQ(e.target.value)}
                            />
                        </div>
                    </div>
                    <NumberField label="Min free stock" unit="kg" min={0} value={minQty} onChange={setMinQty} />
                    <NumberField label="Max price per kg" unit="Rs" min={0} value={maxPrice} onChange={setMaxPrice} />
                    <SelectField
                        label="Sort by"
                        value={sort}
                        onChange={setSort}
                        options={[
                            { value: 'price', label: 'Lowest price' },
                            { value: 'stock', label: 'Most stock' },
                            { value: 'updated', label: 'Recently updated' },
                        ]}
                    />
                    <label className="check-row">
                        <input type="checkbox" checked={availableOnly} onChange={(e) => setAvailableOnly(e.target.checked)} />
                        Available only
                    </label>
                </div>
                <div className="chips" role="group" aria-label="Category">
                    {CATEGORIES.map((c) => (
                        <button key={c.value} type="button" className="chip" aria-pressed={category === c.value} onClick={() => setCategory(c.value)}>
                            {c.label}
                        </button>
                    ))}
                </div>
            </section>

            <Loadable
                result={result}
                empty={(d) => d.length === 0}
                emptyTitle="No listings match"
                emptyText="Try a higher price, less stock, or show listings that are sold out or need checking."
                emptyAction={
                    <button type="button" className="btn ghost" onClick={clearFilters}>
                        Clear filters
                    </button>
                }
            >
                {(listings) => (
                    <div className="listing-grid" aria-busy={result.loading}>
                        {listings.map((l) => (
                            <ListingCard key={l.id} l={l} />
                        ))}
                    </div>
                )}
            </Loadable>
        </div>
    );
}