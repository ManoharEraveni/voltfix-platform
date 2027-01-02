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

function TabIcon({ name }) {
  const props = { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 1.9, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': 'true' };
  if (name === 'home') return <svg {...props}><path d="M3 10.5 12 3l9 7.5" /><path d="M5 9.5V20a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V9.5" /></svg>;
  if (name === 'hubs') return <svg {...props}><path d="M12 21s-6.5-5.6-6.5-11a6.5 6.5 0 1 1 13 0c0 5.4-6.5 11-6.5 11Z" /><circle cx="12" cy="10" r="2.4" /></svg>;
  if (name === 'book') return <svg {...props}><rect x="3.5" y="4.5" width="17" height="16" rx="2.5" /><path d="M8 2.5v4M16 2.5v4M3.5 9.5h17" /><path d="M12 13v4M10 15h4" /></svg>;
  if (name === 'fuel') return <svg {...props}><path d="M5 20V5.5A1.5 1.5 0 0 1 6.5 4h7A1.5 1.5 0 0 1 15 5.5V20" /><path d="M3.5 20h13" /><path d="M7.5 8h5v4h-5z" /><path d="M15 9h2a1.5 1.5 0 0 1 1.5 1.5v5a1.5 1.5 0 0 0 3 0V8l-2.5-2.5" /></svg>;
  if (name === 'track') return <svg {...props}><circle cx="12" cy="12" r="8.5" /><path d="M12 7.5v4.5l3 2" /></svg>;
  if (name === 'account') return <svg {...props}><circle cx="12" cy="8.5" r="3.8" /><path d="M5 20c0-3.6 3.1-6 7-6s7 2.4 7 6" /></svg>;
  return <svg {...props}><rect x="4" y="4" width="16" height="16" rx="3" /><path d="M8 9h8M8 13h8M8 17h5" /></svg>;
}

export function Layout({ children, title = 'Vehicle care, without the guesswork', admin = false, customer = null, bottomNav = null }) {
  const [route, setRoute] = React.useState(location.hash || '#/');
  const [menuOpen, setMenuOpen] = React.useState(false);
  React.useEffect(() => {
    const update = () => { setRoute(location.hash || '#/'); setMenuOpen(false); };
    addEventListener('hashchange', update);
    return () => removeEventListener('hashchange', update);
  }, []);
  const currentPath = (route.split('?')[0] || '#/');
  const link = (hash, label) => <a className={currentPath === hash ? 'active' : ''} href={hash} onClick={() => setMenuOpen(false)}>{label}</a>;
  const userTabs = [
    ['#/', 'Home', 'home'],
    ['#/hubs', 'Hubs', 'hubs'],
    ['#/book', 'Book', 'book'],
    ['#/emergency-petrol', 'Fuel', 'fuel'],
    ['#/track', 'Track', 'track']
  ];
  const isTabActive = hash => {
    if (hash === '#/') return currentPath === '#/' || currentPath === '';
    if (hash === '#/hubs') return currentPath === '#/hubs' || currentPath.startsWith('#/hub/');
    if (hash === '#/track') return currentPath === '#/track' || currentPath === '#/confirmation';
    return currentPath === hash;
  };
  return <div className={`app-shell ${admin ? 'is-admin' : 'is-customer'}${(!admin || (bottomNav && bottomNav.length)) ? ' has-bottom-nav' : ''}${!admin && currentPath === '#/book' ? ' booking-page-active' : ''}`}>
    <header className="topbar"><a className="brand" href={admin ? '#/dashboard' : '#/'}><span className="brand-mark">V</span><span>voltfix<small>{admin ? 'OPERATIONS' : 'HYDERABAD'}</small></span></a>
      {!admin && <nav className="desktop-nav">{link('#/hubs', 'Find a hub')}{link('#/services', 'Services')}{link('#/emergency-petrol', 'Emergency petrol')}{link('#/track', 'Track booking')}{link('#/account', customer ? customer.name : 'Log in')}</nav>}
      {!admin && <div className="topbar-actions"><a className="button button-dark nav-cta" href="#/book">Book repair <span>↗</span></a><a className={`mobile-icon-btn ${currentPath === '#/account' ? 'active' : ''}`} href="#/account" aria-label={customer ? `Account: ${customer.name}` : 'Log in'}><TabIcon name="account" /></a><button type="button" className="mobile-menu-btn" aria-label={menuOpen ? 'Close navigation menu' : 'Open navigation menu'} aria-expanded={menuOpen} onClick={() => setMenuOpen(o => !o)}>{menuOpen ? '✕' : '☰'}</button></div>}
    </header>
    {!admin && menuOpen && <><button type="button" className="mobile-nav-backdrop" aria-label="Close menu" onClick={() => setMenuOpen(false)} /><nav className="mobile-nav" aria-label="Mobile navigation">{link('#/', 'Home')}{link('#/hubs', 'Find a hub')}{link('#/services', 'Services')}{link('#/emergency-petrol', 'Emergency petrol')}{link('#/track', 'Track booking')}{link('#/account', customer ? customer.name : 'Log in')}{link('#/book', 'Book a repair ↗')}</nav></>}
    <main>{children}</main>
    {!admin && <footer className="footer"><span>VoltFix Hyderabad</span><span>EV · Petrol · Diesel · CNG</span><a href="#/track">Need help tracking a repair?</a></footer>}
    {!admin && <nav className="bottom-tab-bar" aria-label="Primary navigation">
      {userTabs.map(([hash, label, icon]) => <a key={hash} href={hash} className={`bottom-tab ${isTabActive(hash) ? 'active' : ''} ${icon === 'book' ? 'is-primary' : ''}`}>
        <span className="bottom-tab-icon"><TabIcon name={icon} /></span>
        <span className="bottom-tab-label">{label}</span>
      </a>)}
    </nav>}
    {admin && bottomNav && bottomNav.length > 0 && <nav className="bottom-tab-bar" aria-label="Operations navigation">
      {bottomNav.map(item => <a key={item.href} href={item.href} className={`bottom-tab ${item.active ? 'active' : ''}`}>
        <span className="bottom-tab-icon"><TabIcon name={item.icon} /></span>
        <span className="bottom-tab-label">{item.label}</span>
      </a>)}
    </nav>}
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
