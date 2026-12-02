import React, { useEffect, useState, useRef } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, useNavigate, useLocation, Routes, Route, Link, Navigate } from 'react-router-dom'
import { TrainFront, ShieldCheck, Search, Plus, LogIn, BrainCircuit, Clock3, CheckCircle2, AlertTriangle, X, Copy, Calendar, MapPin, Armchair, ChevronDown, UserCheck, ShieldAlert, History, ArrowRight } from 'lucide-react'
import stationData from './data/indian_railway_stations_comprehensive.json'
import './style.css'

const api = async (path, opts = {}) => {
  const token = localStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json', ...(opts.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;

  let r;
  try {
    r = await fetch(path, { ...opts, headers });
  } catch (netErr) {
    throw new Error('Network error: Unable to connect to backend server at ' + path);
  }

  const d = await r.json().catch(() => ({}));
  if (!r.ok) {
    const errorMsg = d.message || d.detail || d.error || (d.errors && d.errors.length ? d.errors.map(x => x.defaultMessage || x.message).join(', ') : 'Request failed with status ' + r.status);
    throw new Error(errorMsg);
  }
  return d;
};

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// Indian Railways Coach Classes configuration
const COACH_CLASSES = [
  { code: 'SL', name: 'Sleeper Class (SL)', coaches: Array.from({ length: 14 }, (_, i) => `S${i + 1}`) },
  { code: '3A', name: 'AC 3 Tier (3A)', coaches: Array.from({ length: 16 }, (_, i) => `B${i + 1}`) },
  { code: '2A', name: 'AC 2 Tier (2A)', coaches: Array.from({ length: 6 }, (_, i) => `A${i + 1}`) },
  { code: '1A', name: 'AC First Class (1A)', coaches: ['H1', 'H2', 'H3', 'H4'] },
  { code: '3E', name: 'AC 3 Economy (3E)', coaches: ['M1', 'M2', 'M3', 'M4', 'M5', 'M6'] },
  { code: 'CC', name: 'AC Chair Car (CC)', coaches: Array.from({ length: 8 }, (_, i) => `C${i + 1}`) },
  { code: 'EC', name: 'Executive Chair Car (EC)', coaches: ['E1', 'E2', 'E3', 'E4'] },
  { code: 'EV', name: 'Vistadome AC (EV)', coaches: ['EV1', 'EV2'] },
  { code: '2S', name: 'Second Sitting (2S)', coaches: Array.from({ length: 10 }, (_, i) => `D${i + 1}`) },
  { code: 'GS', name: 'General Sitting (GS)', coaches: ['GS1', 'GS2', 'GS3', 'GS4'] },
  { code: 'HA', name: 'Composite 1st + 2A (HA)', coaches: ['HA1', 'HA2'] },
  { code: 'HB', name: 'Composite 1st + 3A (HB)', coaches: ['HB1', 'HB2'] },
  { code: 'D', name: 'Second Sitting Coach (D)', coaches: ['D1', 'D2', 'D3', 'D4'] }
];

// 8-berth bay pattern generator for 3A and SL (LB: 1,4; MB: 2,5; UB: 3,6; SL: 7; SU: 8)
function getBerthOptions(travelClass) {
  if (!travelClass) return [];

  // 3A, SL, 3E, HB (8-berth bay pattern)
  if (travelClass === '3A' || travelClass === 'SL' || travelClass === '3E' || travelClass === 'HB') {
    const total = travelClass === '3E' ? 80 : 72;
    const berths = [];
    for (let i = 1; i <= total; i++) {
      const rem = i % 8;
      let type = '';
      if (rem === 1 || rem === 4) type = 'LB - Lower Berth';
      else if (rem === 2 || rem === 5) type = 'MB - Middle Berth';
      else if (rem === 3 || rem === 6) type = 'UB - Upper Berth';
      else if (rem === 7) type = 'SL - Side Lower';
      else if (rem === 0) type = 'SU - Side Upper';
      berths.push({ value: String(i), label: `${i} (${type})` });
    }
    return berths;
  }

  // 2A (6-berth bay pattern: LB 1,3; UB 2,4; SL 5; SU 6)
  if (travelClass === '2A') {
    const berths = [];
    for (let i = 1; i <= 54; i++) {
      const rem = i % 6;
      let type = '';
      if (rem === 1 || rem === 3) type = 'LB - Lower Berth';
      else if (rem === 2 || rem === 4) type = 'UB - Upper Berth';
      else if (rem === 5) type = 'SL - Side Lower';
      else if (rem === 0) type = 'SU - Side Upper';
      berths.push({ value: String(i), label: `${i} (${type})` });
    }
    return berths;
  }

  // 1A (Cabins & Coupes)
  if (travelClass === '1A') {
    const berths = [];
    for (let i = 1; i <= 24; i++) {
      const cabin = Math.ceil(i / 2);
      const type = i % 2 === 1 ? 'LB - Lower Berth' : 'UB - Upper Berth';
      berths.push({ value: String(i), label: `${cabin}${i % 2 === 1 ? 'A' : 'B'} (${type})` });
    }
    return berths;
  }

  // HA (Composite 1st + 2A cabins)
  if (travelClass === 'HA') {
    const berths = [];
    for (let i = 1; i <= 12; i++) {
      const cabin = Math.ceil(i / 2);
      const type = i % 2 === 1 ? 'LB - Lower Berth' : 'UB - Upper Berth';
      berths.push({ value: String(i), label: `${cabin}${i % 2 === 1 ? 'A' : 'B'} (${type})` });
    }
    return berths;
  }

  // EV (Vistadome AC - seat numbers)
  if (travelClass === 'EV') {
    const berths = [];
    for (let i = 1; i <= 40; i++) {
      berths.push({ value: String(i), label: `${i} (Seat)` });
    }
    return berths;
  }

  // Chair car / sitting classes use seat numbers
  const seatCounts = { CC: 78, EC: 56, '2S': 108, GS: 90, D: 108 };
  if (seatCounts[travelClass]) {
    const berths = [];
    for (let i = 1; i <= seatCounts[travelClass]; i++) {
      berths.push({ value: String(i), label: `${i} (Seat)` });
    }
    return berths;
  }

  return [];
}

// Searchable station selector with the station dataset
function StationSelect({ label, value, onChange, placeholder }) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const wrapRef = useRef(null);

  useEffect(() => {
    const onDoc = (ev) => {
      if (wrapRef.current && !wrapRef.current.contains(ev.target)) setOpen(false);
    };
    document.addEventListener('mousedown', onDoc);
    return () => document.removeEventListener('mousedown', onDoc);
  }, []);

  const selected = stationData.find(s => s.code === value);
  const q = (query || '').trim().toLowerCase();
  const matches = q
    ? stationData.filter(s => (s.name || '').toLowerCase().includes(q) || (s.code || '').toLowerCase().includes(q)).slice(0, 30)
    : stationData.slice(0, 30);

  return (
    <div className="formGroup">
      <label className="fieldLabel">{label}</label>
      <div className="stationSelectGroup" ref={wrapRef}>
        <div className="stationInputWrapper">
          <MapPin size={15} className="fieldIcon" />
          <input
            className="stationInput"
            value={open ? query : (selected ? `${selected.code} - ${selected.name}` : '')}
            placeholder={placeholder || 'Search station'}
            onFocus={() => { setOpen(true); setQuery(''); }}
            onChange={e => { setQuery(e.target.value); setOpen(true); }}
          />
          {selected && (
            <button type="button" className="stationClearBtn" onClick={() => { onChange(''); setQuery(''); }}>
              <X size={14} />
            </button>
          )}
          <ChevronDown size={16} className="dropdownArrow" />
        </div>
        {open && (
          <div className="stationDropdown">
            {matches.length === 0 ? (
              <div className="stationDropdownEmpty">No matching stations</div>
            ) : matches.map(s => (
              <div
                key={s.code}
                className={`stationOption ${s.code === value ? 'selected' : ''}`}
                onClick={() => { onChange(s.code); setOpen(false); setQuery(''); }}
              >
                <span className="stationCode">{s.code}</span>
                <span className="stationName">{s.name}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

// Navigation Bar
function Nav({ onRegisterComplaint }) {
  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');

  const logout = () => {
    localStorage.clear();
    sessionStorage.clear();
    window.location.href = '/';
  };

  return (
    <>
      <nav>
        <Link to="/" className="brand">
          <TrainFront size={25} />
          Rail Madad <b>AI</b>
        </Link>
        <div className="navlinks">
          {!(token && (role === 'ADMIN' || role === 'OFFICER')) && (
            <Link to="/track">Track</Link>
          )}

          {token && (role === 'ADMIN' || role === 'OFFICER') ? (
            <>
              {role === 'ADMIN' ? (
                <Link to="/admin" className="activeRoleLink">
                  <ShieldAlert size={15} /> Admin Panel
                </Link>
              ) : (
                <Link to="/officer" className="activeRoleLink">
                  <UserCheck size={15} /> Officer Panel
                </Link>
              )}
              <button className="linkbtn" onClick={logout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/officer-login">Officer Login</Link>
              <Link to="/admin-login">Admin Login</Link>
            </>
          )}

          {token && role === 'PASSENGER' && (
            <button className="linkbtn" onClick={logout}>Logout</button>
          )}

          {!(token && (role === 'ADMIN' || role === 'OFFICER')) && (
            <a className="navcta" href="/complaint" onClick={onRegisterComplaint}>
              <Plus size={17} /> Register
            </a>
          )}
        </div>
      </nav>
    </>
  );
}

// Home Page
function Home({ onRegisterComplaint }) {
  return (
    <>
      <section className="hero">
        <div className="heroContent">
          <span className="eyebrow">OFFICIAL RAILWAY GRIEVANCE PORTAL</span>
          <h1>Report it.<br /><em>We’ll route it.</em></h1>
          <p>An intelligent passenger grievance management platform with an AI decision-support layer for real-time classification, urgency scoring, entity extraction, and automated routing to railway authorities.</p>
          <div className="actions">
            <a className="primary" href="/complaint" onClick={onRegisterComplaint}>Register Complaint <Plus size={18} /></a>
            <Link className="secondary" to="/track">Track Complaint <Search size={18} /></Link>
          </div>
        </div>
        <div className="heroCard">
          <div className="heroCardHeader">
            <div className="orb"><BrainCircuit size={28} /></div>
            <div>
              <h3>AI Decision Support</h3>
              <p className="muted" style={{ margin: 0, fontSize: 13 }}>Automated grievance triage engine</p>
            </div>
          </div>
          <p className="heroCardDesc">Understands English &amp; Hindi complaints, calculates urgency scores, maps train entities, and detects duplicate grievances across trains and stations.</p>
          <div className="mini">
            <span>AUTOMATED CLASSIFICATION</span>
            <span>URGENCY SCORING</span>
            <span>OFFICER ROUTING</span>
          </div>
        </div>
      </section>
      <section className="cards">
        <div>
          <TrainFront size={28} />
          <h3>Journey-Aware</h3>
          <p>Train number, PNR, coach, berth, and journey station context are validated and linked with the grievance record.</p>
        </div>
        <div>
          <ShieldCheck size={28} />
          <h3>Officer Verification</h3>
          <p>AI assists with priority triage and categorization, while authorized railway officers review and take direct resolution action.</p>
        </div>
        <div>
          <Clock3 size={28} />
          <h3>Real-Time Tracking</h3>
          <p>Passengers receive a unique grievance reference ID to track live investigation and resolution updates anytime without logging in.</p>
        </div>
      </section>
    </>
  );
}

// Admin Login Component
function AdminLogin() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState('');
  const nav = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    setLoading(true);
    try {
      const d = await api('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email: email.trim(), password })
      });
      if (d.role !== 'ADMIN') {
        setErr('Access denied. Administrator credentials are required.');
        setLoading(false);
        return;
      }
      localStorage.setItem('token', d.token);
      localStorage.setItem('role', d.role);
      nav('/admin');
    } catch (x) {
      setErr(x.message || 'Login failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="center">
      <form className="panel auth" onSubmit={submit}>
        <span className="eyebrow">RAILWAY ADMINISTRATOR</span>
        <h2>Admin Login</h2>
        <p className="muted" style={{ marginTop: 0, marginBottom: 16, fontSize: 13 }}>
          Restricted access for authorized railway administrators.
        </p>
        <input
          type="email"
          placeholder="Administrator email"
          value={email}
          required
          onChange={e => setEmail(e.target.value)}
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          required
          minLength="6"
          onChange={e => setPassword(e.target.value)}
        />
        {err && <div className="error">{err}</div>}
        <button className="primary full" disabled={loading}>
          {loading ? 'Signing in...' : 'Sign in as Admin'}
        </button>
        <Link to="/officer-login" style={{ display: 'inline-block', marginTop: 14, fontSize: 13, color: 'var(--blue)', fontWeight: 600 }}>
          Officer login →
        </Link>
      </form>
    </div>
  );
}

// Officer Login Component
function OfficerLogin() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState('');
  const nav = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    setLoading(true);
    try {
      const d = await api('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email: email.trim(), password })
      });
      if (d.role !== 'OFFICER' && d.role !== 'ADMIN') {
        setErr('Access denied. Officer credentials are required.');
        setLoading(false);
        return;
      }
      localStorage.setItem('token', d.token);
      localStorage.setItem('role', d.role);
      nav(d.role === 'ADMIN' ? '/admin' : '/officer');
    } catch (x) {
      setErr(x.message || 'Login failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="center">
      <form className="panel auth" onSubmit={submit}>
        <span className="eyebrow">RAILWAY OFFICER</span>
        <h2>Officer Login</h2>
        <p className="muted" style={{ marginTop: 0, marginBottom: 16, fontSize: 13 }}>
          Sign in to review, resolve and route passenger grievances.
        </p>
        <input
          type="email"
          placeholder="Officer email"
          value={email}
          required
          onChange={e => setEmail(e.target.value)}
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          required
          minLength="6"
          onChange={e => setPassword(e.target.value)}
        />
        {err && <div className="error">{err}</div>}
        <button className="primary full" disabled={loading}>
          {loading ? 'Signing in...' : 'Sign in as Officer'}
        </button>
        <Link to="/admin-login" style={{ display: 'inline-block', marginTop: 14, fontSize: 13, color: 'var(--blue)', fontWeight: 600 }}>
          Admin login →
        </Link>
      </form>
    </div>
  );
}

// Complaint Registration Form (Public, No login / no email verification required)
function ComplaintForm() {
  const [cats, setCats] = useState([]);
  const [subs, setSubs] = useState([]);
  const [cat, setCat] = useState('');
  const [subCat, setSubCat] = useState('');
  const [travelClass, setTravelClass] = useState('');
  const [coach, setCoach] = useState('');
  const [berth, setBerth] = useState('');
  const [fromStation, setFromStation] = useState('');
  const [toStation, setToStation] = useState('');
  const [trainNumber, setTrainNumber] = useState('');
  const [pnr, setPnr] = useState('');
  const [journeyDate, setJourneyDate] = useState('');
  const [description, setDescription] = useState('');

  const [errors, setErrors] = useState({});
  const [msg, setMsg] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [successModal, setSuccessModal] = useState(null);
  const nav = useNavigate();

  useEffect(() => {
    api('/api/reference/categories')
      .then(data => setCats(Array.isArray(data) ? data : []))
      .catch(e => console.error('Failed to load categories:', e));
  }, []);

  useEffect(() => {
    if (cat) {
      api('/api/reference/categories/' + cat + '/subcategories')
        .then(data => setSubs(Array.isArray(data) ? data : []))
        .catch(() => setSubs([]));
    } else {
      setSubs([]);
      setSubCat('');
    }
  }, [cat]);

  const coachOptions = COACH_CLASSES.find(c => c.code === travelClass)?.coaches || [];
  const berthOptions = getBerthOptions(travelClass);

  const resetForm = () => {
    setCat('');
    setSubCat('');
    setTravelClass('');
    setCoach('');
    setBerth('');
    setFromStation('');
    setToStation('');
    setTrainNumber('');
    setPnr('');
    setJourneyDate('');
    setDescription('');
    setErrors({});
    setMsg('');
  };

  async function submit(e) {
    e.preventDefault();

    const formErrors = {};
    if (!travelClass) formErrors.travelClass = 'Please select a travel class.';
    if (!trainNumber.trim()) formErrors.trainNumber = 'Train number is required.';
    if (!cat) formErrors.category = 'Please select a grievance category.';
    if (!description.trim() || description.trim().length < 10) formErrors.description = 'Please describe your grievance (at least 10 characters).';

    if (Object.keys(formErrors).length > 0) {
      setErrors(formErrors);
      setMsg('Please correct the highlighted errors before submitting.');
      return;
    }
    setErrors({});

    let stationStr = null;
    const fromObj = stationData.find(s => s.code === fromStation);
    const toObj = stationData.find(s => s.code === toStation);

    if (fromObj && toObj) {
      stationStr = `${fromObj.code} (${fromObj.name}) to ${toObj.code} (${toObj.name})`;
      if (stationStr.length > 115) {
        stationStr = `${fromObj.code} – ${toObj.code}`;
      }
    } else if (fromObj) {
      stationStr = `${fromObj.code} – ${fromObj.name}`;
    } else if (toObj) {
      stationStr = `${toObj.code} – ${toObj.name}`;
    }

    const payload = {
      trainNumber: trainNumber.trim() || null,
      pnr: pnr.trim() || null,
      coach: coach ? coach.trim() : (travelClass ? travelClass : null),
      berth: berth ? berth.trim() : null,
      station: stationStr,
      journeyDate: journeyDate && journeyDate.trim() !== '' ? journeyDate : null,
      language: (/[\u0900-\u097F]/.test(description || '')) ? 'HI' : 'EN',
      description: description.trim(),
      categoryId: Number(cat),
      subcategoryId: subCat ? Number(subCat) : null
    };

    setSubmitting(true);
    setMsg('');
    try {
      const d = await api('/api/complaints', {
        method: 'POST',
        body: JSON.stringify(payload)
      });

      const refNumber = d.complaintNumber || 'RM-SUCCESS';
      setSuccessModal({
        complaintNumber: refNumber,
        status: d.status || 'SUBMITTED',
        message: d.message || 'Your complaint has been successfully registered in the central Rail Madad database.'
      });
      resetForm();
    } catch (x) {
      setMsg(x.message || 'Failed to submit complaint. Please check your inputs.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="page">
      {successModal && (
        <div className="modalOverlay">
          <div className="modalCard">
            <div className="modalSuccessIcon">
              <CheckCircle2 size={44} color="#16a34a" />
            </div>
            <span className="eyebrow" style={{ background: '#dcfce7', color: '#15803d', margin: '0 auto 8px' }}>
              SAVED TO DATABASE
            </span>
            <h2>Grievance Registered Successfully</h2>
            <p className="muted">Your complaint reference number has been generated. Please keep this ID for live status tracking:</p>

            <div className="modalIdBadge">
              <strong>{successModal.complaintNumber}</strong>
            </div>

            <div className="modalNotice">
              <BrainCircuit size={18} color="var(--blue)" style={{ flexShrink: 0 }} />
              <span>AI triage engine is analyzing priority urgency, extracting voyage entities, and notifying the designated railway officer.</span>
            </div>

            <div className="modalActions" style={{ marginTop: 20 }}>
              <button
                className="primary"
                onClick={() => nav('/track?id=' + successModal.complaintNumber)}>
                <Search size={15} /> Track Status
              </button>
              <button className="secondary" onClick={() => setSuccessModal(null)}>
                Register Another
              </button>
            </div>
          </div>
        </div>
      )}

      <div className="formWrapper">
        <div className="formHeaderSection">
          <span className="eyebrow">PASSENGER GRIEVANCE REGISTRATION</span>
          <h2>Register Rail Complaint</h2>
          <p className="muted">Sign in with your passenger account to register a grievance. Your complaint is recorded in the central database and prioritized via AI.</p>
        </div>

        <form className="panel formpanel" onSubmit={submit}>
          {/* Section 1: Ticket & Train Information */}
          <div className="formSection">
            <h4 className="sectionTitle">
              <TrainFront size={16} color="var(--blue)" />
              1. Train &amp; Ticket Details
            </h4>
            <div className="grid3">
              <div className="formGroup">
                <label className="fieldLabel">Travel Class <span className="req">*</span></label>
                <select
                  className={errors.travelClass ? 'inputError' : ''}
                  value={travelClass}
                  onChange={e => { setTravelClass(e.target.value); setCoach(''); setBerth(''); }}
                >
                  <option value="">Select class</option>
                  {COACH_CLASSES.map(c => <option key={c.code} value={c.code}>{c.name}</option>)}
                </select>
                {errors.travelClass && <span className="fieldError">{errors.travelClass}</span>}
              </div>

              <div className="formGroup">
                <label className="fieldLabel">Coach</label>
                <select value={coach} onChange={e => setCoach(e.target.value)} disabled={!travelClass}>
                  <option value="">{travelClass ? 'Select coach' : 'Select class first'}</option>
                  {coachOptions.map(c => <option key={c} value={c}>{c}</option>)}
                </select>
              </div>

              <div className="formGroup">
                <label className="fieldLabel">Berth / Seat</label>
                <select value={berth} onChange={e => setBerth(e.target.value)} disabled={!travelClass}>
                  <option value="">{travelClass ? 'Select berth / seat' : 'Select class first'}</option>
                  {berthOptions.map(b => <option key={b.value} value={b.value}>{b.label}</option>)}
                </select>
              </div>
            </div>

            <div className="grid3">
              <div className="formGroup">
                <label className="fieldLabel">Train Number <span className="req">*</span></label>
                <input
                  className={errors.trainNumber ? 'inputError' : ''}
                  value={trainNumber}
                  placeholder="e.g. 12951"
                  onChange={e => setTrainNumber(e.target.value)}
                />
                {errors.trainNumber && <span className="fieldError">{errors.trainNumber}</span>}
              </div>

              <div className="formGroup">
                <label className="fieldLabel">PNR Number</label>
                <input
                  value={pnr}
                  placeholder="10 digit PNR (optional)"
                  onChange={e => setPnr(e.target.value)}
                />
              </div>

              <div className="formGroup">
                <label className="fieldLabel">Journey Date</label>
                <input
                  type="date"
                  value={journeyDate}
                  onChange={e => setJourneyDate(e.target.value)}
                />
              </div>
            </div>
          </div>

          
          <div className="formSection">
            <h4 className="sectionTitle">
              <MapPin size={16} color="var(--blue)" />
              2. Journey Stations
            </h4>
            <div className="grid2">
              <StationSelect
                label="From Station"
                value={fromStation}
                onChange={setFromStation}
                placeholder="Search boarding station"
              />
              <StationSelect
                label="To Station"
                value={toStation}
                onChange={setToStation}
                placeholder="Search destination station"
              />
            </div>
          </div>

          {/* Section 3: Grievance Category */}
          <div className="formSection">
            <h4 className="sectionTitle">
              <AlertTriangle size={16} color="var(--blue)" />
              3. Grievance Category
            </h4>
            <div className="grid2">
              <div className="formGroup">
                <label className="fieldLabel">Category <span className="req">*</span></label>
                <select
                  className={errors.category ? 'inputError' : ''}
                  value={cat}
                  onChange={e => setCat(e.target.value)}
                >
                  <option value="">Select category</option>
                  {cats.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
                {errors.category && <span className="fieldError">{errors.category}</span>}
              </div>

              <div className="formGroup">
                <label className="fieldLabel">Subcategory</label>
                <select value={subCat} onChange={e => setSubCat(e.target.value)} disabled={!cat}>
                  <option value="">{cat ? 'Select subcategory (optional)' : 'Select category first'}</option>
                  {subs.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
                </select>
              </div>
            </div>
          </div>

          {/* Section 4: Description */}
          <div className="formSection">
            <h4 className="sectionTitle">
              <Armchair size={16} color="var(--blue)" />
              4. Describe Your Grievance
            </h4>
            <div className="formGroup">
              <label className="fieldLabel">Grievance Description <span className="req">*</span></label>
              <textarea
                className={errors.description ? 'inputError' : ''}
                rows="7"
                value={description}
                placeholder="Describe your issue in English or Hindi. Include any relevant details such as staff behaviour, cleanliness, security, food quality, etc."
                onChange={e => setDescription(e.target.value)}
              />
              {errors.description && <span className="fieldError">{errors.description}</span>}
            </div>
            {msg && <div className="error" style={{ marginTop: 12 }}>{msg}</div>}
          </div>

          <div className="formSubmitRow">
            <button type="submit" className="primary" disabled={submitting}>
              {submitting ? 'Submitting...' : <><Plus size={16} /> Submit Complaint</>}
            </button>
            <button
              type="button"
              className="secondary"
              onClick={() => {
                resetForm();
                setMsg('');
              }}
            >
              Reset Form
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

// Passenger Auth Modal (Sign In / Sign Up)
function PassengerAuthModal({
  showPassengerAuth,
  onClose,
  passengerTab,
  setPassengerTab,
  passengerEmail,
  setPassengerEmail,
  passengerPassword,
  setPassengerPassword,
  passengerFullName,
  setPassengerFullName,
  passengerConfirmPassword,
  setPassengerConfirmPassword,
  passengerPhone,
  setPassengerPhone,
  passengerErrors,
  setPassengerErrors
}) {
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);

  if (!showPassengerAuth) return null;

  const submitSignIn = async (e) => {
    e.preventDefault();
    if (submitting) return;

    const email = passengerEmail.trim();
    const validation = {};
    if (!email) validation.email = 'Email address is required';
    else if (!EMAIL_RE.test(email)) validation.email = 'Enter a valid email address';
    if (!passengerPassword) validation.password = 'Password is required';
    if (Object.keys(validation).length) {
      setPassengerErrors(validation);
      return;
    }

    setPassengerErrors({});
    setSubmitting(true);
    try {
      const d = await api('/api/passenger/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password: passengerPassword })
      });
      if (!d.token) throw new Error('Invalid email or password');
      if ((d.role || '').toUpperCase() !== 'PASSENGER') {
        throw new Error('This is not a passenger account. Use the Admin or Officer login.');
      }
      localStorage.setItem('token', d.token);
      localStorage.setItem('role', 'PASSENGER');
      onClose();
      navigate('/complaint');
    } catch (x) {
      setPassengerErrors({ email: x.message || 'Invalid email or password' });
    } finally {
      setSubmitting(false);
    }
  };

  const submitSignUp = async (e) => {
    e.preventDefault();
    if (submitting) return;

    const fullName = passengerFullName.trim();
    const email = passengerEmail.trim();
    const validation = {};
    if (!fullName) validation.fullName = 'Full name is required';
    if (!email) validation.email = 'Email address is required';
    else if (!EMAIL_RE.test(email)) validation.email = 'Enter a valid email address';
    if (!passengerPassword) validation.password = 'Password is required';
    else if (passengerPassword.length < 6) validation.password = 'Password must be at least 6 characters';
    if (!passengerConfirmPassword) validation.confirmPassword = 'Please confirm your password';
    else if (passengerPassword !== passengerConfirmPassword) validation.confirmPassword = 'Passwords do not match';
    if (Object.keys(validation).length) {
      setPassengerErrors(validation);
      return;
    }

    setPassengerErrors({});
    setSubmitting(true);
    try {
      const d = await api('/api/passenger/auth/register', {
        method: 'POST',
        body: JSON.stringify({
          fullName,
          email,
          password: passengerPassword,
          phone: passengerPhone.trim() || null
        })
      });
      if (!d.token) throw new Error('Registration failed');
      if ((d.role || '').toUpperCase() !== 'PASSENGER') {
        throw new Error('Registration failed. Please try again.');
      }
      localStorage.setItem('token', d.token);
      localStorage.setItem('role', 'PASSENGER');
      onClose();
      navigate('/complaint');
    } catch (x) {
      setPassengerErrors({ email: x.message || 'Registration failed. Email may already be registered.' });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modalOverlay" onClick={e => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="modalCard" onClick={e => e.stopPropagation()}>
        <div className="modalHeader">
          <span className="modalTitle">{passengerTab === 'signin' ? 'Sign In' : 'Create Account'}</span>
          <button type="button" className="modalCloseBtn" onClick={onClose} aria-label="Close">×</button>
        </div>

        <div className="modalTabs">
          <button type="button" className={passengerTab === 'signin' ? 'active' : ''} onClick={() => { setPassengerTab('signin'); setPassengerErrors({}); }}>Sign In</button>
          <button type="button" className={passengerTab === 'signup' ? 'active' : ''} onClick={() => { setPassengerTab('signup'); setPassengerErrors({}); }}>Create Account</button>
        </div>

        {passengerTab === 'signin' ? (
          <form className="modalForm" onSubmit={submitSignIn}>
            <div className="formGroup">
              <label className="fieldLabel">Email Address</label>
              <input
                type="email"
                value={passengerEmail}
                onChange={e => setPassengerEmail(e.target.value)}
                placeholder="enter your email"
                required
              />
              {passengerErrors.email && <span className="fieldError">{passengerErrors.email}</span>}
            </div>
            <div className="formGroup">
              <label className="fieldLabel">Password</label>
              <input
                type="password"
                value={passengerPassword}
                onChange={e => setPassengerPassword(e.target.value)}
                placeholder="enter your password"
                required
                minLength={6}
              />
              {passengerErrors.password && <span className="fieldError">{passengerErrors.password}</span>}
            </div>
            <button type="submit" className="primary full">{submitting ? 'Signing in...' : 'Sign In'}</button>
            <p className="muted" style={{ marginTop: 10 }}>
              Don't have an account? <a style={{ cursor: 'pointer' }} onClick={() => { setPassengerTab('signup'); setPassengerErrors({}); }}>Create Account</a>
            </p>
          </form>
        ) : (
          <form className="modalForm" onSubmit={submitSignUp}>
            <div className="formGroup">
              <label className="fieldLabel">Full Name</label>
              <input
                type="text"
                value={passengerFullName}
                onChange={e => setPassengerFullName(e.target.value)}
                placeholder="your full name"
                required
              />
              {passengerErrors.fullName && <span className="fieldError">{passengerErrors.fullName}</span>}
            </div>
            <div className="formGroup">
              <label className="fieldLabel">Email Address</label>
              <input
                type="email"
                value={passengerEmail}
                onChange={e => setPassengerEmail(e.target.value)}
                placeholder="enter your email"
                required
              />
              {passengerErrors.email && <span className="fieldError">{passengerErrors.email}</span>}
            </div>
            <div className="formGroup">
              <label className="fieldLabel">Password</label>
              <input
                type="password"
                value={passengerPassword}
                onChange={e => setPassengerPassword(e.target.value)}
                placeholder="create a password"
                required
                minLength={6}
              />
              {passengerErrors.password && <span className="fieldError">{passengerErrors.password}</span>}
            </div>
            <div className="formGroup">
              <label className="fieldLabel">Confirm Password</label>
              <input
                type="password"
                value={passengerConfirmPassword}
                onChange={e => setPassengerConfirmPassword(e.target.value)}
                placeholder="confirm password"
                required
              />
              {passengerErrors.confirmPassword && <span className="fieldError">{passengerErrors.confirmPassword}</span>}
            </div>
            <div className="formGroup">
              <label className="fieldLabel">Phone (optional)</label>
              <input
                type="tel"
                value={passengerPhone}
                onChange={e => setPassengerPhone(e.target.value)}
                placeholder="phone number"
              />
            </div>
            <button type="submit" className="primary full">{submitting ? 'Creating...' : 'Create Account'}</button>
            <p className="muted" style={{ marginTop: 10 }}>
              Already have an account? <a style={{ cursor: 'pointer' }} onClick={() => { setPassengerTab('signin'); setPassengerErrors({}); }}>Sign In</a>
            </p>
          </form>
        )}

        <div className="modalFooter">
          <button type="button" className="secondary" onClick={onClose}>Cancel</button>
        </div>
      </div>
    </div>
  );
}

// Track Complaint Component (Public, No Login Required)
function Track() {
  const location = useLocation();
  const [num, setNum] = useState('');
  const [c, setC] = useState(null);
  const [err, setErr] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    const qId = params.get('id');
    if (qId) {
      setNum(qId);
      lookup(qId);
    }
  }, [location.search]);

  async function lookup(complaintId) {
    if (!complaintId) return;
    setLoading(true);
    setErr('');
    try {
      const data = await api('/api/complaints/track/' + complaintId.trim().toUpperCase());
      setC(data);
    } catch (x) {
      setC(null);
      const msg = (x.message || '').toLowerCase();
      if (msg.includes('not found') || msg.includes('404')) {
        setErr('Complaint Not Found. Please verify your reference ID.');
      } else {
        setErr(x.message || 'Complaint not found. Please verify your reference ID.');
      }
    } finally {
      setLoading(false);
    }
  }

  function go(e) {
    e.preventDefault();
    lookup(num);
  }

  return (
    <div className="page" style={{ maxWidth: 960 }}>
      <div className="panel track" style={{ width: '100%' }}>
        <span className="eyebrow">COMPLAINT TRACKING</span>
        <h2>Track Grievance Status</h2>
        <p className="muted">Public tracking portal. Enter your complaint reference ID (e.g. RM-20260101-00042) to view live investigation status and history.</p>

        <form className="search" onSubmit={go}>
          <input
            value={num}
            onChange={e => setNum(e.target.value)}
            placeholder="Enter Complaint Reference ID"
            required
          />
          <button type="submit" className="primary" disabled={loading}>
            {loading ? 'Searching...' : <><Search size={16} /> Track Grievance</>}
          </button>
        </form>

        {err && <div className="error" style={{ marginTop: 16 }}>{err}</div>}

        {c && (
          <div className="ticket" style={{ marginTop: 24 }}>
            <div className="ticketHeader">
              <div>
                <small className="muted">COMPLAINT REFERENCE ID</small>
                <h3 className="ticketId">{c.complaintNumber}</h3>
              </div>
              <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                <span className={`badge p-${c.priority}`}>{c.priority || 'MEDIUM'}</span>
                <span className={`badge s-${c.status}`}>{c.status || 'SUBMITTED'}</span>
              </div>
            </div>

            <div className="ticketGrid">
              <div><span>Category</span><b>{c.category || 'Pending AI Triage'}</b></div>
              <div><span>Subcategory</span><b>{c.subcategory || '—'}</b></div>
              <div><span>Train Number</span><b>{c.trainNumber || '—'}</b></div>
              <div><span>Coach / Berth</span><b>{c.coach ? `${c.coach} / ${c.berth || '—'}` : '—'}</b></div>
              <div><span>Route / Station</span><b>{c.fromStation && c.toStation ? `${c.fromStation} → ${c.toStation}` : (c.toStation || c.fromStation || '—')}</b></div>
              <div><span>PNR Number</span><b>{c.pnr || '—'}</b></div>
              <div><span>Assigned Department</span><b>{c.department || 'AI Routing in Progress'}</b></div>
              <div><span>Assigned Officer</span><b>{c.assignedOfficer || '—'}</b></div>
              <div><span>Journey Date</span><b>{c.journeyDate || '—'}</b></div>
              <div><span>Registered On</span><b>{c.createdAt ? new Date(c.createdAt).toLocaleDateString() : '—'}</b></div>
            </div>

            <div className="ticketDesc">
              <small className="muted" style={{ fontWeight: 700, fontSize: 11 }}>REGISTERED GRIEVANCE DESCRIPTION:</small>
              <p style={{ margin: '4px 0 0', fontSize: 13.5, lineHeight: 1.55 }}>{c.description}</p>
            </div>

            {/* Status History Timeline */}
            <div className="timelineContainer">
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <History size={16} color="var(--blue)" />
                <h4 style={{ margin: 0, fontSize: 14, textTransform: 'uppercase', letterSpacing: 0.3 }}>
                  Status History &amp; Resolution Timeline
                </h4>
              </div>

              {c.statusHistory && c.statusHistory.length > 0 ? (
                <div className="timelineList">
                  {c.statusHistory.map((h, i) => (
                    <div key={h.id || i} className="timelineItem">
                      <div className="timelineDot" />
                      <div className="timelineLine" />
                      <div className="timelineHeader">
                        <span className="timelineTitle">
                          Status Changed to <span className={`badge s-${h.newStatus}`}>{h.newStatus}</span>
                        </span>
                        <span className="timelineTime">
                          {h.createdAt ? new Date(h.createdAt).toLocaleString() : ''}
                        </span>
                      </div>
                      {h.note && <p className="timelineNote">{h.note}</p>}
                      <div className="timelineBy">Updated by: {h.changedBy || 'Railway System / Officer'}</div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="timelineList">
                  <div className="timelineItem">
                    <div className="timelineDot" />
                    <div className="timelineHeader">
                      <span className="timelineTitle">
                        Grievance Registered: <span className="badge s-SUBMITTED">SUBMITTED</span>
                      </span>
                      <span className="timelineTime">
                        {c.createdAt ? new Date(c.createdAt).toLocaleString() : 'Recorded in database'}
                      </span>
                    </div>
                    <p className="timelineNote">Complaint successfully logged and queued for AI priority triage.</p>
                  </div>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

// Shared Grievance Operations Component (Used by Admin & Officer Panels)
function GrievanceOperationsPanel({ panelTitle, eyebrowText, requiredRole }) {
  const [items, setItems] = useState([]);
  const [solvedItems, setSolvedItems] = useState([]);
  const [selected, setSelected] = useState(null);
  const [analysis, setAnalysis] = useState(null);
  const [loadingAi, setLoadingAi] = useState(false);
  const [acting, setActing] = useState(false);
  const [toast, setToast] = useState(null);
  const nav = useNavigate();

  const currentRole = localStorage.getItem('role');
  const token = localStorage.getItem('token');

  // Role-based route protection
  useEffect(() => {
    if (!token) {
      nav(requiredRole === 'ADMIN' ? '/admin-login' : '/officer-login');
      return;
    }
    if (requiredRole === 'ADMIN' && currentRole !== 'ADMIN') {
      nav('/admin-login');
      return;
    }
    if (requiredRole === 'OFFICER' && currentRole !== 'OFFICER' && currentRole !== 'ADMIN') {
      nav('/officer-login');
      return;
    }
  }, [token, currentRole, requiredRole, nav]);

  const priorityOrder = { CRITICAL: 1, HIGH: 2, MEDIUM: 3, LOW: 4 };

  const sortComplaints = (list) => {
    if (!Array.isArray(list)) return [];
    return [...list].sort((a, b) => {
      const pA = priorityOrder[a.priority] || 5;
      const pB = priorityOrder[b.priority] || 5;
      if (pA !== pB) return pA - pB;
      const dateA = a.createdAt ? new Date(a.createdAt).getTime() : 0;
      const dateB = b.createdAt ? new Date(b.createdAt).getTime() : 0;
      return dateB - dateA;
    });
  };

  const showToast = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(null), 3500);
  };

  const fetchSolved = async () => {
    try {
      const data = await api('/api/officer/complaints/solved');
      setSolvedItems(Array.isArray(data) ? data : []);
      return data;
    } catch (e) {
      console.error('Failed to load solved queue:', e);
      return [];
    }
  };

  const fetchQueue = async () => {
    try {
      const data = await api('/api/officer/complaints');
      const sorted = sortComplaints(data);
      setItems(sorted);
      return sorted;
    } catch (e) {
      console.error('Failed to load queue:', e);
      return [];
    }
  };

  const selectRow = async (c) => {
    setSelected(c);
    setLoadingAi(true);
    try {
      const existing = await api('/api/ai/analysis/' + c.id);
      setAnalysis(existing);
    } catch {
      setAnalysis(null);
    } finally {
      setLoadingAi(false);
    }
  };

  useEffect(() => {
    fetchQueue().then(sorted => {
      if (sorted.length > 0 && !selected) {
        selectRow(sorted[0]);
      }
    });
    fetchSolved();
  }, []);

  const runAiInspect = async () => {
    if (!selected) return;
    setLoadingAi(true);
    try {
      const res = await api('/api/ai/analyze/' + selected.id, { method: 'POST' });
      setAnalysis(res);
      showToast(`AI analysis generated for ${selected.complaintNumber}`);
    } catch (e) {
      showToast(`AI inspection error: ${e.message}`);
    } finally {
      setLoadingAi(false);
    }
  };

  const solveComplaint = async (complaintNumber) => {
    const num = complaintNumber || selected?.complaintNumber;
    if (!num) return;
    setActing(true);
    try {
      const result = await api(`/api/officer/complaints/${num}/resolve`, { method: 'POST' });
      const emailMsg = result.emailSent ? ' Notification email sent to passenger.' : '';
      showToast(`Complaint ${num} marked as SOLVED.${emailMsg}`);
      const updated = await fetchQueue();
      fetchSolved();
      if (selected && selected.complaintNumber === num) {
        setSelected(null);
        setAnalysis(null);
        if (updated.length > 0) selectRow(updated[0]);
      } else {
        const current = updated.find(x => x.complaintNumber === selected?.complaintNumber);
        if (current) setSelected(current);
      }
    } catch (e) {
      showToast(`Failed to solve: ${e.message}`);
    } finally {
      setActing(false);
    }
  };

  const rejectComplaint = async (complaintNumber) => {
    const num = complaintNumber || selected?.complaintNumber;
    if (!num) return;
    if (!window.confirm(`Are you sure you want to reject complaint ${num}? This will remove it from the active database.`)) {
      return;
    }
    const reason = window.prompt('Optional rejection reason (leave blank if none):');
    setActing(true);
    try {
      await api(`/api/officer/complaints/${num}/reject`, {
        method: 'POST',
        body: JSON.stringify({ reason: reason || 'Rejected by officer/admin' })
      });
      showToast(`Complaint ${num} rejected and removed.`);
      const updated = await fetchQueue();
      if (selected?.complaintNumber === num) {
        if (updated.length > 0) {
          selectRow(updated[0]);
        } else {
          setSelected(null);
          setAnalysis(null);
        }
      }
    } catch (e) {
      showToast(`Failed to reject: ${e.message}`);
    } finally {
      setActing(false);
    }
  };

  return (
    <div className="page dashPage">
      {toast && (
        <div className="toastSuccess" role="alert">
          <CheckCircle2 size={18} />
          <span>{toast}</span>
        </div>
      )}

      <div className="dashHead">
        <div>
          <span className="eyebrow">{eyebrowText}</span>
          <h2>{panelTitle}</h2>
        </div>
        <div className="dashMeta">
          <span className="queueCountBadge">
            <b>{items.length}</b> Active Grievance{items.length !== 1 ? 's' : ''}
          </span>
        </div>
      </div>

      <div className="dashboard">
        {/* Left Section: Responsive Complaint Table */}
        <div className="dashLeft">
          <div className="tablePanel">
            <div className="tableToolbar">
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <TrainFront size={17} color="var(--blue)" />
                <span style={{ fontWeight: 700, fontSize: 13.5 }}>Priority Queue</span>
              </div>
              <span className="muted" style={{ fontSize: 11.5 }}>
                Sort: CRITICAL → HIGH → MEDIUM → LOW
              </span>
            </div>

            {items.length === 0 ? (
              <div style={{ padding: '60px 20px', textAlign: 'center' }}>
                <CheckCircle2 size={44} color="#16a34a" style={{ margin: '0 auto 12px' }} />
                <h3>No pending complaints</h3>
                <p className="muted">All passenger grievances are currently resolved.</p>
              </div>
            ) : (
              <div className="tableWrapper">
                <table className="complaintTable">
                  <thead>
                    <tr>
                      <th className="colSelect">Select</th>
                      <th>Complaint ID</th>
                      <th>Train</th>
                      <th>Station</th>
                      <th>Coach / Berth</th>
                      <th>Category</th>
                      <th>Priority</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {items.map(c => {
                      const isSel = selected?.id === c.id;
                      return (
                        <tr
                          key={c.id}
                          className={isSel ? 'selectedRow' : ''}
                          onClick={() => selectRow(c)}
                        >
                          <td className="colSelect">
                            <input
                              type="checkbox"
                              className="rowCheckbox"
                              checked={isSel}
                              onChange={() => selectRow(c)}
                              onClick={e => e.stopPropagation()}
                            />
                          </td>
                          <td className="idCell">{c.complaintNumber}</td>
                          <td><b>{c.trainNumber || '—'}</b></td>
                          <td>{c.station || '—'}</td>
                          <td>{c.coach ? `${c.coach}/${c.berth || '—'}` : '—'}</td>
                          <td>{c.category?.name || '—'}</td>
                          <td>
                            <span className={`badge p-${c.priority}`}>{c.priority}</span>
                          </td>
                          <td>
                            <span className={`badge s-${c.status}`}>{c.status}</span>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          {/* Solved Complaint Queue */}
          <div className="tablePanel" style={{ marginTop: 16 }}>
            <div className="tableToolbar">
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <CheckCircle2 size={17} color="#15803d" />
                <span style={{ fontWeight: 700, fontSize: 13.5 }}>Solved Complaint Queue</span>
              </div>
              <span className="muted" style={{ fontSize: 11.5 }}>
                <b>{solvedItems.length}</b> solved
              </span>
            </div>
            {solvedItems.length === 0 ? (
              <div style={{ padding: '30px 20px', textAlign: 'center' }}>
                <p className="muted">No solved complaints yet.</p>
              </div>
            ) : (
              <div className="tableWrapper">
                <table className="complaintTable">
                  <thead>
                    <tr>
                      <th>Complaint ID</th>
                      <th>Category</th>
                      <th>Priority</th>
                      <th>Train</th>
                      <th>Coach / Berth</th>
                      <th>Assigned Officer</th>
                      <th>Solved Date</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {solvedItems.map(c => (
                      <tr key={c.id}>
                        <td className="idCell">{c.complaintNumber}</td>
                        <td>{c.category?.name || '—'}</td>
                        <td><span className={`badge p-${c.priority}`}>{c.priority}</span></td>
                        <td><b>{c.trainNumber || '—'}</b></td>
                        <td>{c.coach ? `${c.coach}/${c.berth || '—'}` : '—'}</td>
                        <td>{c.assignedOfficerName || '—'}</td>
                        <td>{c.updatedAt ? new Date(c.updatedAt).toLocaleString() : '—'}</td>
                        <td><span className="badge s-SOLVED">SOLVED</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>

        {/* Right Section: Sticky Detail & AI Analysis Panel */}
        <div className="dashRight">
          {/* Selected Complaint Detail & Quick Actions */}
          <div className="panel detailPanel">
            {selected ? (
              <>
                <div className="detailHeader">
                  <div>
                    <span className="eyebrow" style={{ fontSize: 9, padding: '3px 8px', marginBottom: 4 }}>
                      SELECTED GRIEVANCE
                    </span>
                    <h3 style={{ margin: '3px 0 0', color: 'var(--blue)', fontSize: 18 }}>
                      {selected.complaintNumber}
                    </h3>
                  </div>
                  <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                    <span className={`badge p-${selected.priority}`}>{selected.priority}</span>
                    <span className={`badge s-${selected.status}`}>{selected.status}</span>
                  </div>
                </div>

                <div className="detailGrid">
                  <div>
                    <small>Train Number</small>
                    <b>{selected.trainNumber || '—'}</b>
                  </div>
                  <div>
                    <small>Station Route</small>
                    <b>{selected.station || '—'}</b>
                  </div>
                  <div>
                    <small>Coach / Berth</small>
                    <b>{selected.coach ? `${selected.coach}/${selected.berth || '—'}` : '—'}</b>
                  </div>
                  <div>
                    <small>Category</small>
                    <b>{selected.category?.name || '—'}</b>
                  </div>
                  <div>
                    <small>Journey Date</small>
                    <b>{selected.journeyDate || '—'}</b>
                  </div>
                  <div>
                    <small>PNR Number</small>
                    <b>{selected.pnr || '—'}</b>
                  </div>
                </div>

                {selected.description && (
                  <div className="detailDesc">
                    <small style={{ color: 'var(--muted)', fontWeight: 600, fontSize: 11 }}>PASSENGER GRIEVANCE DESCRIPTION:</small>
                    <p style={{ margin: '4px 0 0' }}>{selected.description}</p>
                  </div>
                )}

                {/* Primary Action Buttons for Selected Complaint */}
                <div className="detailActions">
                  <button
                    className="btnActionSolve"
                    onClick={() => solveComplaint(selected.complaintNumber)}
                    disabled={acting}
                  >
                    <CheckCircle2 size={15} /> {acting ? 'Processing...' : 'Action / Solve'}
                  </button>
                  <button
                    className="btnActionReject"
                    onClick={() => rejectComplaint(selected.complaintNumber)}
                    disabled={acting}
                  >
                    <X size={15} /> Reject
                  </button>
                  <button
                    className="btnActionInspect"
                    onClick={runAiInspect}
                    disabled={loadingAi}
                  >
                    <BrainCircuit size={15} /> {loadingAi ? 'Analyzing...' : 'Run AI Inspection'}
                  </button>
                </div>
              </>
            ) : (
              <div style={{ padding: '40px 20px', textAlign: 'center' }}>
                <BrainCircuit size={40} color="var(--muted)" style={{ margin: '0 auto 10px' }} />
                <p className="muted">Select a grievance from the queue to view details and take action.</p>
              </div>
            )}
          </div>

          {/* AI Analysis Panel */}
          <div className="panel aiPanel">
            <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 6 }}>
              <div className="aiIconBadge"><BrainCircuit size={17} color="#ffffff" /></div>
              <div>
                <h3 style={{ margin: 0, fontSize: 15 }}>AI Decision Support</h3>
                <p className="muted" style={{ margin: 0, fontSize: 12 }}>
                  {loadingAi ? 'Analyzing grievance semantics, priority scoring, and duplicate embeddings...' : 'Automated triage insight for the selected grievance'}
                </p>
              </div>
            </div>

            {loadingAi && <div className="aiPulseBar" />}

            {analysis ? (
              <>
                <div className="aiGrid">
                  <span>Language<b>{analysis.language || '—'}</b></span>
                  <span>Category<b>{analysis.predictedCategory || '—'}</b></span>
                  <span>Sentiment<b>{analysis.sentiment || '—'}</b></span>
                  <span>Priority Score<b>{analysis.priorityScore != null ? analysis.priorityScore.toFixed(2) : '—'}</b></span>
                  <span>Recommended<b>{analysis.recommendedPriority || 'MEDIUM'}</b></span>
                  <span>Related Cases<b>{analysis.duplicateCount != null ? analysis.duplicateCount : '—'}</b></span>
                </div>
                {analysis.explanation && (
                  <div className="aiExplanationBox">
                    <span>{analysis.explanation}</span>
                  </div>
                )}
              </>
            ) : (
              <p className="muted" style={{ marginTop: 12 }}>
                No AI analysis loaded. Click “Run AI Inspection” to generate recommendations for the selected grievance.
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

// Admin Operations Panel
function AdminPanel() {
  return (
    <GrievanceOperationsPanel
      panelTitle="Admin Operations Console"
      eyebrowText="RAILWAY ADMINISTRATOR"
      requiredRole="ADMIN"
    />
  );
}

// Officer Operations Panel
function OfficerPanel() {
  return (
    <GrievanceOperationsPanel
      panelTitle="Grievance Operations Console"
      eyebrowText="RAILWAY OFFICER"
      requiredRole="OFFICER"
    />
  );
}

// Gate for the complaint page: only an authenticated passenger may submit
function ComplaintGate({ onRequireAuth }) {
  useEffect(() => {
    onRequireAuth();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div className="page">
      <div className="panel" style={{ maxWidth: 560, margin: '32px auto', textAlign: 'center' }}>
        <h2>Passenger sign-in required</h2>
        <p className="muted">Sign in or create a passenger account to register a complaint.</p>
        <button type="button" className="primary" onClick={onRequireAuth}>Passenger Sign In</button>
      </div>
    </div>
  );
}

function App() {
  const navigate = useNavigate();
  const [showPassengerAuth, setShowPassengerAuth] = useState(false);
  const [passengerTab, setPassengerTab] = useState('signin');
  const [passengerEmail, setPassengerEmail] = useState('');
  const [passengerPassword, setPassengerPassword] = useState('');
  const [passengerFullName, setPassengerFullName] = useState('');
  const [passengerConfirmPassword, setPassengerConfirmPassword] = useState('');
  const [passengerPhone, setPassengerPhone] = useState('');
  const [passengerErrors, setPassengerErrors] = useState({});

  const closePassengerAuth = () => {
    setShowPassengerAuth(false);
    setPassengerTab('signin');
    setPassengerEmail('');
    setPassengerPassword('');
    setPassengerFullName('');
    setPassengerConfirmPassword('');
    setPassengerPhone('');
    setPassengerErrors({});
  };

  const openPassengerAuth = () => {
    setPassengerTab('signin');
    setPassengerErrors({});
    setShowPassengerAuth(true);
  };

  // Single source of truth for the Register Complaint action
  const handleRegisterClick = (e) => {
    if (e) e.preventDefault();
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');
    if (token && role === 'PASSENGER') {
      navigate('/complaint');
      return;
    }
    openPassengerAuth();
  };

  const isPassenger = Boolean(localStorage.getItem('token') && localStorage.getItem('role') === 'PASSENGER');

  return (
    <>
      <Nav onRegisterComplaint={handleRegisterClick} />
      <PassengerAuthModal
        showPassengerAuth={showPassengerAuth}
        onClose={closePassengerAuth}
        passengerTab={passengerTab}
        setPassengerTab={setPassengerTab}
        passengerEmail={passengerEmail}
        setPassengerEmail={setPassengerEmail}
        passengerPassword={passengerPassword}
        setPassengerPassword={setPassengerPassword}
        passengerFullName={passengerFullName}
        setPassengerFullName={setPassengerFullName}
        passengerConfirmPassword={passengerConfirmPassword}
        setPassengerConfirmPassword={setPassengerConfirmPassword}
        passengerPhone={passengerPhone}
        setPassengerPhone={setPassengerPhone}
        passengerErrors={passengerErrors}
        setPassengerErrors={setPassengerErrors}
      />
      <Routes>
        <Route path="/" element={<Home onRegisterComplaint={handleRegisterClick} />} />
        <Route path="/complaint" element={isPassenger ? <ComplaintForm /> : <ComplaintGate onRequireAuth={openPassengerAuth} />} />
        <Route path="/track" element={<Track />} />
        <Route path="/admin-login" element={<AdminLogin />} />
        <Route path="/officer-login" element={<OfficerLogin />} />
        <Route path="/admin" element={<AdminPanel />} />
        <Route path="/officer" element={<OfficerPanel />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  );
}

createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    <App />
  </BrowserRouter>
);
