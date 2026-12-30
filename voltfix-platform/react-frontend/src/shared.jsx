import React from 'react';

export async function api(path, options = {}) {
  const token = window.sessionStorage.getItem('voltfix-customer-token');
  const headers = { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: `Bearer ${token}` } : {}), ...options.headers };
  const response = await fetch(path, {
    ...options,
    credentials: 'same-origin',
    headers
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(body.message || body.error || `Request failed (${response.status})`);
  return body;
}

export const POWER_TYPES = [
  ['EV', 'Electric'], ['PETROL', 'Petrol'], ['DIESEL', 'Diesel'], ['CNG', 'CNG']
];
export const VEHICLE_CLASSES = [
  ['SCOOTER', 'Scooter'], ['MOTORCYCLE', 'Motorcycle'], ['AUTO', 'Auto / E-Rickshaw'], ['CAR', 'Car']
];
export function vehicleCode(power, vehicleClass) {
  return power === 'EV' && vehicleClass === 'MOTORCYCLE' ? 'EV_BIKE' : `${power}_${vehicleClass}`;
}
export function vehicleLabel(code) {
  const parts = code === 'EV_BIKE' ? ['EV', 'MOTORCYCLE'] : code.split('_');
  const power = POWER_TYPES.find(([value]) => value === parts[0])?.[1] || parts[0];
  const kind = VEHICLE_CLASSES.find(([value]) => value === parts.slice(1).join('_'))?.[1] || parts.slice(1).join(' ');
  return `${power} ${kind}`;
}
export const money = value => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value || 0));
export const pretty = value => String(value || '').replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, char => char.toUpperCase());

export function Layout({ children, title = 'Vehicle care, without the guesswork', admin = false, customer = null }) {
  const [route, setRoute] = React.useState(location.hash || '#/');
  const [menuOpen, setMenuOpen] = React.useState(false);
  React.useEffect(() => {
    const update = () => { setRoute(location.hash || '#/'); setMenuOpen(false); };
    addEventListener('hashchange', update);
    return () => removeEventListener('hashchange', update);
  }, []);
  const link = (hash, label) => <a className={route.split('?')[0] === hash ? 'active' : ''} href={hash} onClick={() => setMenuOpen(false)}>{label}</a>;
  return <div className="app-shell">
    <header className="topbar"><a className="brand" href={admin ? '#/dashboard' : '#/'}><span className="brand-mark">V</span><span>voltfix<small>{admin ? 'OPERATIONS' : 'HYDERABAD'}</small></span></a>
      {!admin && <nav className="desktop-nav">{link('#/hubs', 'Find a hub')}{link('#/services', 'Services')}{link('#/emergency-petrol', 'Emergency petrol')}{link('#/track', 'Track booking')}{link('#/account', customer ? customer.name : 'Log in')}</nav>}
      {!admin && <div className="topbar-actions"><a className="button button-dark nav-cta" href="#/book">Book repair <span>↗</span></a><button type="button" className="mobile-menu-btn" aria-label={menuOpen ? 'Close navigation menu' : 'Open navigation menu'} aria-expanded={menuOpen} onClick={() => setMenuOpen(o => !o)}>{menuOpen ? '✕' : '☰'}</button></div>}
    </header>
    {!admin && menuOpen && <nav className="mobile-nav" aria-label="Mobile navigation">{link('#/', 'Home')}{link('#/hubs', 'Find a hub')}{link('#/services', 'Services')}{link('#/emergency-petrol', 'Emergency petrol')}{link('#/track', 'Track booking')}{link('#/account', customer ? customer.name : 'Log in')}{link('#/book', 'Book a repair ↗')}</nav>}
    <main>{children}</main>
    {!admin && <footer className="footer"><span>VoltFix Hyderabad</span><span>EV · Petrol · Diesel · CNG</span><a href="#/track">Need help tracking a repair?</a></footer>}
  </div>;
}

export function PageIntro({ eyebrow, title, description, action }) {
  return <div className="page-intro"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p>{description}</p></div>{action}</div>;
}
export function Notice({ children, tone = 'error' }) { return children ? <div className={`notice notice-${tone}`}>{children}</div> : null; }
export function Loading() { return <div className="loading"><span className="spinner" /> Loading VoltFix…</div>; }
export function VehiclePicker({ power, setPower, vehicleClass, setVehicleClass }) {
  return <div className="vehicle-picker"><label>Power type<select value={power} onChange={e => setPower(e.target.value)}>{POWER_TYPES.map(([v, label]) => <option key={v} value={v}>{label}</option>)}</select></label>
    <label>Vehicle class<select value={vehicleClass} onChange={e => setVehicleClass(e.target.value)}>{VEHICLE_CLASSES.map(([v, label]) => <option key={v} value={v}>{label}</option>)}</select></label></div>;
}
export function Field({ label, children, className = '' }) { return <label className={`field ${className}`}><span>{label}</span>{children}</label>; }
