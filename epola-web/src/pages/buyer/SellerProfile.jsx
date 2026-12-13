import { Link, useParams } from 'react-router-dom';
import { PageHeader } from '../../components/Bits.jsx';
import DataTable from '../../components/DataTable.jsx';
import ProduceIcon from '../../components/ProduceIcon.jsx';
import { ErrorState, LoadingState } from '../../components/States.jsx';
import StatusPill from '../../components/StatusPill.jsx';
import useApi from '../../hooks/useApi.js';
import { formatKg, formatRs } from '../../utils/format.js';
import { SellerCard } from './ListingDetails.jsx';
import './buyer.css';


export default function SellerProfile() {
  const { id } = useParams();
  const seller = useApi(`/sellers/${id}`);
  const listings = useApi('/listings?availableOnly=false&sort=price');

  if (seller.loading && !seller.data) return <LoadingState label="Loading stall…" />;
  if (!seller.data) {
    return (
      <div className="page">
        <ErrorState
          error={seller.error}
          title={seller.error?.status === 404 ? 'This seller is not on ePola' : undefined}
          onRetry={seller.error?.status === 404 ? undefined : seller.reload}
        />
      </div>
    );
  }
  const s = seller.data;
  const mine = (listings.data ?? []).filter((l) => l.sellerId === s.id);

  return (
    <div className="page">
      <PageHeader title={s.displayName} subtitle={`${s.type === 'FARMER' ? 'Farmer' : 'Stallholder'} · ${s.locationLabel}`} back={{ to: -1, label: 'Back' }} />
      <div className="layout-side">
        <section className="card" aria-labelledby="today-list">
          <h2 id="today-list" style={{ marginBottom: 10 }}>
            Today at this {s.stallCode ? 'stall' : 'seller'}
          </h2>
          {listings.loading && !listings.data && <LoadingState />}
          {listings.data && mine.length === 0 && <p className="muted">Nothing listed today.</p>}
          {mine.length > 0 && (
            <DataTable
              caption={`Listings from ${s.displayName}`}
              rows={mine}
              columns={[
                {
                  key: 'produce',
                  label: 'Produce',
                  render: (l) => (
                    <Link to={`/buyer/listings/${l.id}`} className="produce-name" style={{ textDecoration: 'none' }}>
                      <ProduceIcon icon={l.icon} size={32} />
                      <span>
                        <b>{l.produceName}</b>
                        <span>{l.gradeNote}</span>
                      </span>
                    </Link>
                  ),
                },
                { key: 'stock', label: 'In stock', num: true, render: (l) => formatKg(l.qtyKg) },
                { key: 'price', label: 'Price / kg', num: true, render: (l) => <b>{formatRs(l.pricePerKg)}</b> },
                { key: 'status', label: 'Status', render: (l) => <StatusPill status={l.status} /> },
              ]}
            />
          )}
        </section>
        <div className="stack side-first">
          <SellerCard seller={s} />
          {s.about && (
            <section className="card">
              <h2>About</h2>
              <p style={{ marginTop: 8 }}>{s.about}</p>
            </section>
          )}
        </div>
      </div>
    </div>
  );
}
