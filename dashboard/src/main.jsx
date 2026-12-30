import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { apiUrl } from './api';
import './style.css';

function App() {
  const [metrics, setMetrics] = useState({ totalTransactions: 0, blocked: 0, review: 0 });
  const [status, setStatus] = useState('');
  const [clientName, setClientName] = useState('Demo Client');
  const [client, setClient] = useState(null);
  const [eventUser, setEventUser] = useState('user-123');
  const [eventType, setEventType] = useState('payment');
  const [metadata, setMetadata] = useState('{"amount":15000,"country":"US","suspicious":false}');
  const [eventStatus, setEventStatus] = useState('');
  const [scoreUser, setScoreUser] = useState('user-123');
  const [scoreStatus, setScoreStatus] = useState('');
  const [form, setForm] = useState({
    customerId: 'customer-1', amount: '125.50', merchant: 'Example Merchant',
    country: 'IN', ip: '203.0.113.10', deviceId: 'device-1',
    timestamp: new Date().toISOString()
  });

  const load = () => fetch(apiUrl('/api/dashboard/metrics'))
    .then(async r => {
      const text = await r.text();
      if (!r.ok) throw new Error(`Dashboard API returned ${r.status}: ${text || 'empty response'}`);
      return JSON.parse(text);
    })
    .then(setMetrics)
    .catch(error => setStatus(`Backend unavailable: ${error.message}`));
  useEffect(() => { load(); const id = setInterval(load, 5000); return () => clearInterval(id); }, []);

  const submit = async e => {
    e.preventDefault();
    const response = await fetch(apiUrl('/api/fraud/score'), {
      method: 'POST', headers: {'Content-Type':'application/json'},
      body: JSON.stringify({...form, amount: Number(form.amount)})
    });
    const data = await response.json();
    setStatus(response.ok ? `Score ${data.score}: ${data.decision}` : JSON.stringify(data));
    load();
  };

  const registerClient = async () => {
    try {
      const response = await fetch(apiUrl('/api/demo/clients/register'), {
        method: 'POST', headers: {'Content-Type':'application/json'},
        body: JSON.stringify({name: clientName})
      });
      const text = await response.text();
      const data = text ? JSON.parse(text) : {};
      if (!response.ok) throw new Error(data.message || `Registration failed (${response.status})`);
      setClient(data);
      setEventStatus(`Registered ${data.clientId}`);
    } catch (error) {
      setClient(null);
      setEventStatus(`Registration failed: ${error.message}`);
    }
  };

  const submitEvent = async () => {
    if (!client) {
      setEventStatus('Register a client first');
      return;
    }
    let parsed;
    try {
      parsed = JSON.parse(metadata);
    } catch {
      setEventStatus('Metadata must be valid JSON');
      return;
    }
    const response = await fetch(apiUrl('/api/demo/events'), {
      method: 'POST',
      headers: {'Content-Type':'application/json', 'X-API-Key': client.apiKey},
      body: JSON.stringify({userId:eventUser, type:eventType, metadata:parsed})
    });
    const data = await response.json();
    setEventStatus(response.ok ? `Score ${data.score}: ${data.decision}` : JSON.stringify(data));
  };

  const getScore = async () => {
    if (!client) {
      setScoreStatus('Register a client first');
      return;
    }
    const response = await fetch(apiUrl(`/api/demo/scores/${encodeURIComponent(scoreUser)}`), {
      headers: {'X-API-Key': client.apiKey}
    });
    const data = await response.json();
    setScoreStatus(response.ok ? `Score ${data.score}: ${data.decision}` : JSON.stringify(data));
  };

  const change = e => setForm({...form, [e.target.name]: e.target.value});
  return <main>
    <h1>Fraud Engine Dashboard</h1>
    <section className="cards">
      <article><b>{metrics.totalTransactions}</b><span>Total transactions</span></article>
      <article><b>{metrics.blocked}</b><span>Blocked</span></article>
      <article><b>{metrics.review}</b><span>Review</span></article>
    </section>
    <form onSubmit={submit}>
      <h2>Submit transaction</h2>
      {Object.keys(form).map(key => <label key={key}>{key}
        <input name={key} value={form[key]} onChange={change} required/>
      </label>)}
      <button>Score transaction</button>
    </form>
    {status && <p className="status">{status}</p>}
    <section className="demo">
      <h2>Live API Demo</h2>
      <h3>1. Register Client</h3>
      <label>Client name<input value={clientName} onChange={e=>setClientName(e.target.value)}/></label>
      <button onClick={registerClient}>Register Client</button>
      {client && <p>Client ID: <code>{client.clientId}</code><br/>API Key: <code>{client.apiKey}</code></p>}
      <h3>2. Submit Event</h3>
      <label>User ID<input value={eventUser} onChange={e=>setEventUser(e.target.value)}/></label>
      <label>Type<input value={eventType} onChange={e=>setEventType(e.target.value)}/></label>
      <label>Metadata JSON<textarea value={metadata} onChange={e=>setMetadata(e.target.value)} rows="5"/></label>
      <button onClick={submitEvent}>Submit Event</button>
      {eventStatus && <p className="status">{eventStatus}</p>}
      <h3>3. Get Fraud Score</h3>
      <label>User ID<input value={scoreUser} onChange={e=>setScoreUser(e.target.value)}/></label>
      <button onClick={getScore}>Get Score</button>
      {scoreStatus && <p className="status">{scoreStatus}</p>}
    </section>
  </main>;
}

createRoot(document.getElementById('root')).render(<App />);
