import Icon from './Icon.jsx';



export function LoadingState({ label = 'Loading…' }) {
  return (
    <div className="state" role="status" aria-live="polite">
      <div className="spinner" aria-hidden="true" />
      <span>{label}</span>
    </div>
  );
}

export function EmptyState({ title, children, action }) {
  return (
    <div className="state">
      <h2>{title}</h2>
      {children && <p>{children}</p>}
      {action}
    </div>
  );
}


export function ErrorState({ error, title, onRetry }) {
  const offline = error?.status === 0;
  return (
    <div className="state error" role="alert">
      <Icon name={offline ? 'offline' : 'alert'} size={32} />
      <h2>{title ?? (offline ? "You're offline" : 'Something went wrong')}</h2>
      <p>{error?.message ?? String(error ?? '')}</p>
      {onRetry && (
        <button type="button" className="btn ghost" onClick={onRetry}>
          Try again
        </button>
      )}
    </div>
  );
}


export function Loadable({ result, children, empty, emptyTitle = 'Nothing here yet', emptyText, emptyAction, errorTitle }) {
  const { data, error, loading, reload } = result;
  if (data == null && loading) return <LoadingState />;
  if (data == null && error) return <ErrorState error={error} title={errorTitle} onRetry={reload} />;
  if (data == null) return null;
  if (empty && empty(data)) {
    return (
      <EmptyState title={emptyTitle} action={emptyAction}>
        {emptyText}
      </EmptyState>
    );
  }
  return children(data);
}
