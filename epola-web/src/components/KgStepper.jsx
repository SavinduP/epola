import { useEffect, useId, useState } from 'react';
import Icon from './Icon.jsx';
import './KgStepper.css';

export default function KgStepper({value, onChange, min = 1, max, step = 1, label, minReason, maxReason, size}) {
  const id = useId();
  const [text, setText] = useState(String(value ?? min));

  useEffect(() => setText(String(value ?? min)), [value, min]);

  const clamp = (n) => Math.max(min, max != null ? Math.min(max, n) : n);
  const commit = (n) => {
    const next = clamp(Number.isFinite(n) ? Math.round(n) : min);
    setText(String(next));
    if (next !== value) onChange(next);
  };

  const atMin = value <= min;
  const atMax = max != null && value >= max;
  let message = null;
  if (atMax && maxReason) message = maxReason;
  else if (atMin && minReason) message = minReason;

  return (
    <div className={`kg-stepper${size === 'large' ? ' large' : ''}`}>
      {label && (
        <label className="field-label" htmlFor={id}>
          {label}
        </label>
      )}
      <div className="kg-stepper-row">
        <button type="button" aria-label="Less" disabled={atMin} onClick={() => commit((value ?? min) - step)}>
          <Icon name="minus" size={20} />
        </button>
        <div className="kg-stepper-box">
          <input
            id={id}
            type="number"
            inputMode="numeric"
            min={min}
            max={max}
            step={step}
            value={text}
            aria-describedby={message ? `${id}-msg` : undefined}
            onChange={(e) => setText(e.target.value)}
            onBlur={() => commit(Number(text))}
            onKeyDown={(e) => {
              if (e.key === 'Enter') commit(Number(text));
            }}
          />
          <span>kg</span>
        </div>
        <button type="button" aria-label="More" disabled={atMax} onClick={() => commit((value ?? min) + step)}>
          <Icon name="plus" size={20} />
        </button>
      </div>
      {message && (
        <span className="kg-stepper-msg" id={`${id}-msg`} role="status">
          {message}
        </span>
      )}
    </div>
  );
}
