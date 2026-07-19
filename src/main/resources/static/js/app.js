const API = '/api';

/* ---------------- helpers ---------------- */
function pad(n){return n.toString().padStart(2,'0');}
function fmtTime(iso){
  const d = new Date(iso);
  return pad(d.getHours())+':'+pad(d.getMinutes())+' \u00b7 '+d.toLocaleDateString(undefined,{month:'short',day:'numeric'});
}
async function api(path, options={}){
  const res = await fetch(API+path, {
    headers:{'Content-Type':'application/json'},
    ...options
  });
  if(!res.ok){
    let message = 'Request failed ('+res.status+')';
    try{ const body = await res.json(); if(body.message) message = body.message; }catch(e){}
    throw new Error(message);
  }
  if(res.status === 204) return null;
  return res.json();
}

/* ---------------- tabs ---------------- */
document.querySelectorAll('.tab').forEach(t=>{
  t.addEventListener('click',()=>{
    document.querySelectorAll('.tab').forEach(x=>x.classList.remove('active'));
    document.querySelectorAll('.view').forEach(x=>x.classList.remove('active'));
    t.classList.add('active');
    document.getElementById('view-'+t.dataset.view).classList.add('active');
    if(t.dataset.view==='board') renderBoard();
    if(t.dataset.view==='manage') renderManage();
    if(t.dataset.view==='book') renderBookOptions();
    if(t.dataset.view==='bookings') renderBookings();
    if(t.dataset.view==='track') renderTrackOptions();
  });
});

/* ---------------- clock ---------------- */
function tickClock(){
  document.getElementById('clock').textContent = new Date().toLocaleTimeString();
}
setInterval(tickClock,1000); tickClock();

/* ---------------- board ---------------- */
function flapWord(text){
  return '<span class="flap">'+text.toUpperCase().split('').map(c=>`<span class="flap-char">${c===' '?'&nbsp;':c}</span>`).join('')+'</span>';
}
function statusClass(status){ return 'status-'+status; }

async function renderBoard(){
  const body = document.getElementById('board-body');
  let flights;
  try{ flights = await api('/flights'); }
  catch(e){ body.innerHTML = '<div class="empty">FAILED TO LOAD FLIGHTS: '+e.message+'</div>'; return; }

  if(flights.length===0){ body.innerHTML = '<div class="empty">NO FLIGHTS SCHEDULED</div>'; return; }
  body.innerHTML = flights.map(f=>`
    <div class="board-row">
      <div>${flapWord(f.flightNumber)}</div>
      <div class="dest-cell">${f.origin}<small>${f.originCode}</small></div>
      <div class="dest-cell">${f.destination}<small>${f.destinationCode}</small></div>
      <div>${f.gate}</div>
      <div>${fmtTime(f.departureTime)}</div>
      <div><span class="status-pill ${statusClass(f.status)}">${f.status.replace('_',' ')}</span></div>
      <div><button class="icon-btn" title="Delete flight" onclick="deleteFlight(${f.id})">\u2715</button></div>
    </div>`).join('');
}

/* ---------------- manage ---------------- */
async function renderManage(){
  const body = document.getElementById('manage-body');
  let flights;
  try{ flights = await api('/flights'); }
  catch(e){ body.innerHTML = '<div class="empty">FAILED TO LOAD: '+e.message+'</div>'; return; }

  if(flights.length===0){ body.innerHTML='<div class="empty">NO FLIGHTS. ADD ONE \u2192</div>'; return; }
  body.innerHTML = flights.map(f=>{
    const pct = Math.round((f.bookedSeats/f.totalSeats)*100);
    return `<div class="board-row" style="grid-template-columns:100px 1fr 90px 90px 40px;">
      <div>${f.flightNumber}</div>
      <div class="dest-cell">${f.originCode} \u2192 ${f.destinationCode}<small>${fmtTime(f.departureTime)}</small></div>
      <div>${f.bookedSeats}/${f.totalSeats}
        <div class="seats-bar"><div class="seats-fill" style="width:${pct}%"></div></div>
      </div>
      <div><span class="status-pill ${statusClass(f.status)}">${f.status.replace('_',' ')}</span></div>
      <div><button class="icon-btn" onclick="deleteFlight(${f.id})">\u2715</button></div>
    </div>`;
  }).join('');
}

async function addFlight(){
  const errorEl = document.getElementById('add-flight-error');
  errorEl.textContent = '';

  const depart = document.getElementById('f-depart').value;
  const arrive = document.getElementById('f-arrive').value;

  const payload = {
    flightNumber: document.getElementById('f-no').value.trim(),
    origin: document.getElementById('f-origin').value.trim(),
    originCode: document.getElementById('f-origin-code').value.trim(),
    destination: document.getElementById('f-dest').value.trim(),
    destinationCode: document.getElementById('f-dest-code').value.trim(),
    departureTime: depart,
    arrivalTime: arrive,
    gate: document.getElementById('f-gate').value.trim(),
    aircraft: document.getElementById('f-aircraft').value.trim(),
    totalSeats: parseInt(document.getElementById('f-seats').value) || 0,
    price: parseFloat(document.getElementById('f-price').value) || 0
  };

  try{
    await api('/flights', {method:'POST', body: JSON.stringify(payload)});
    ['f-no','f-origin','f-origin-code','f-dest','f-dest-code','f-depart','f-arrive','f-gate','f-aircraft']
      .forEach(id=>document.getElementById(id).value='');
    document.getElementById('f-seats').value=180;
    document.getElementById('f-price').value=240;
    renderManage(); renderBoard();
  }catch(e){
    errorEl.textContent = e.message;
  }
}

async function deleteFlight(id){
  if(!confirm('Delete this flight? Any associated bookings will also be removed.')) return;
  try{
    await api('/flights/'+id, {method:'DELETE'});
    renderManage(); renderBoard(); renderBookOptions(); renderBookings(); renderTrackOptions();
  }catch(e){ alert('Could not delete flight: '+e.message); }
}

/* ---------------- booking ---------------- */
let allFlightsCache = [];

async function renderBookOptions(){
  const sel = document.getElementById('b-flight');
  let flights;
  try{ flights = await api('/flights'); }
  catch(e){ sel.innerHTML = '<option>Failed to load flights</option>'; return; }

  allFlightsCache = flights;
  const avail = flights.filter(f => (f.totalSeats - f.bookedSeats) > 0 && f.status!=='LANDED' && f.status!=='CANCELLED');
  if(avail.length===0){ sel.innerHTML='<option>No flights available</option>'; document.getElementById('book-preview').innerHTML=''; return; }
  sel.innerHTML = avail.map(f=>`<option value="${f.id}">${f.flightNumber} \u00b7 ${f.originCode} \u2192 ${f.destinationCode} \u00b7 ${fmtTime(f.departureTime)}</option>`).join('');
  renderBookPreview();
}

function renderBookPreview(){
  const id = parseInt(document.getElementById('b-flight').value);
  const f = allFlightsCache.find(x=>x.id===id);
  const el = document.getElementById('book-preview');
  if(!f){ el.innerHTML=''; return; }
  const left = f.totalSeats - f.bookedSeats;
  el.innerHTML = `
    <div class="ticket-row"><span>Route</span><b>${f.origin} (${f.originCode}) \u2192 ${f.destination} (${f.destinationCode})</b></div>
    <div class="ticket-row"><span>Departure</span><b>${fmtTime(f.departureTime)}</b></div>
    <div class="ticket-row"><span>Aircraft</span><b>${f.aircraft}</b></div>
    <div class="ticket-row"><span>Seats Left</span><b>${left}</b></div>
    <div class="ticket-row"><span>Price / Seat</span><b>$${f.price}</b></div>
  `;
}

async function bookTicket(){
  const flightId = parseInt(document.getElementById('b-flight').value);
  const name = document.getElementById('b-name').value.trim();
  const passport = document.getElementById('b-passport').value.trim();
  const seats = parseInt(document.getElementById('b-seats').value) || 1;
  const resultEl = document.getElementById('book-result');

  if(!flightId){ alert('Select a valid flight.'); return; }
  if(!name){ alert('Enter passenger name.'); return; }

  try{
    const ticket = await api('/tickets', {method:'POST', body: JSON.stringify({
      flightId, passengerName:name, passportId:passport, seats
    })});
    const f = allFlightsCache.find(x=>x.id===flightId);
    resultEl.innerHTML = `
      <div class="ticket">
        <div class="ticket-row"><span>Passenger</span><b>${ticket.passengerName}</b></div>
        <div class="ticket-row"><span>Flight</span><b>${ticket.flightNumber}</b></div>
        ${f ? `<div class="ticket-row"><span>Departure</span><b>${fmtTime(f.departureTime)}</b></div>` : ''}
        <div class="ticket-row"><span>Seats</span><b>${ticket.seatsBooked}</b></div>
        <div class="ticket-code">${ticket.bookingCode}</div>
        <div class="ticket-row"><span>Total Paid</span><b>$${ticket.totalPrice.toFixed(2)}</b></div>
      </div>`;
    document.getElementById('b-name').value='';
    document.getElementById('b-passport').value='';
    document.getElementById('b-seats').value=1;
    renderManage(); renderBoard(); renderBookOptions();
  }catch(e){
    resultEl.innerHTML = `<div class="error-text">${e.message}</div>`;
  }
}

/* ---------------- bookings list ---------------- */
async function renderBookings(){
  const wrap = document.getElementById('bookings-list');
  let tickets, flights;
  try{
    [tickets, flights] = await Promise.all([api('/tickets'), api('/flights')]);
  }catch(e){ wrap.innerHTML = '<div class="empty">FAILED TO LOAD: '+e.message+'</div>'; return; }

  if(tickets.length===0){ wrap.innerHTML='<div class="empty">NO BOOKINGS YET \u2014 BOOK A TICKET TO SEE IT HERE</div>'; return; }
  wrap.innerHTML = tickets.map(t=>{
    const f = flights.find(x=>x.id===t.flightId);
    const route = f ? `${f.originCode} \u2192 ${f.destinationCode} \u00b7 ${fmtTime(f.departureTime)}` : 'Flight removed';
    return `<div class="booking-item">
      <div class="meta"><b>${t.bookingCode}</b> \u00b7 ${t.passengerName} \u00b7 ${t.seatsBooked} seat(s)<br>${route}</div>
      <button class="icon-btn" title="Cancel booking" onclick="cancelBooking('${t.bookingCode}')">\u2715</button>
    </div>`;
  }).join('');
}

async function cancelBooking(code){
  if(!confirm('Cancel booking '+code+'?')) return;
  try{
    await api('/tickets/'+encodeURIComponent(code), {method:'DELETE'});
    renderBookings(); renderManage(); renderBoard(); renderBookOptions();
  }catch(e){ alert('Could not cancel booking: '+e.message); }
}

/* ---------------- tracking ---------------- */
async function renderTrackOptions(){
  const sel = document.getElementById('t-flight');
  let flights;
  try{ flights = await api('/flights'); }
  catch(e){ sel.innerHTML = '<option>Failed to load</option>'; return; }

  if(flights.length===0){ sel.innerHTML='<option>No flights</option>'; document.getElementById('track-card-wrap').innerHTML=''; return; }
  const current = sel.value;
  sel.innerHTML = flights.map(f=>`<option value="${f.id}">${f.flightNumber} \u00b7 ${f.originCode} \u2192 ${f.destinationCode}</option>`).join('');
  if(current && flights.some(f=>String(f.id)===current)) sel.value = current;
  renderTrack();
}

async function renderTrack(){
  const id = parseInt(document.getElementById('t-flight').value);
  const wrap = document.getElementById('track-card-wrap');
  if(!id){ wrap.innerHTML='<div class="empty">SELECT A FLIGHT TO TRACK</div>'; return; }

  let f;
  try{ f = await api('/flights/'+id); }
  catch(e){ wrap.innerHTML = '<div class="empty">FAILED TO LOAD: '+e.message+'</div>'; return; }

  const st = f.status;
  const pct = f.progressPercent;
  const etaStr = st==='LANDED' ? 'Arrived' : (st==='SCHEDULED'||st==='BOARDING' ? 'Not departed' :
    Math.max(0, Math.round((new Date(f.arrivalTime) - new Date())/60000))+' min');
  const alt = st==='IN_AIR' ? (30000 + Math.round(Math.sin(Date.now()/5000)*2000)) : 0;
  const speed = st==='IN_AIR' ? (480 + Math.round(Math.cos(Date.now()/4000)*30)) : 0;

  wrap.innerHTML = `
    <div class="track-card">
      <div class="track-top">
        <div>
          <div class="track-flightno">${f.flightNumber}</div>
          <div style="color:var(--text-dim);font-family:var(--font-display);font-size:12px;margin-top:4px;">${f.aircraft} \u00b7 Gate ${f.gate}</div>
        </div>
        <span class="status-pill ${statusClass(st)}">${st.replace('_',' ')}</span>
      </div>
      <div class="track-route">
        <div class="route-code">${f.originCode}</div>
        <div class="route-line">
          <div class="route-progress" style="width:${pct}%"></div>
          <div class="plane" style="left:${pct}%">\u2708</div>
        </div>
        <div class="route-code">${f.destinationCode}</div>
      </div>
      <div class="route-labels"><span>${f.origin}</span><span>${pct}% complete</span><span>${f.destination}</span></div>
      <div class="track-stats">
        <div class="stat"><label>Altitude</label><div class="val">${alt.toLocaleString()} ft</div></div>
        <div class="stat"><label>Speed</label><div class="val">${speed} mph</div></div>
        <div class="stat"><label>ETA</label><div class="val">${etaStr}</div></div>
        <div class="stat"><label>Seats Filled</label><div class="val">${f.bookedSeats}/${f.totalSeats}</div></div>
      </div>
    </div>
  `;
}

setInterval(()=>{
  if(document.getElementById('view-track').classList.contains('active')) renderTrack();
  if(document.getElementById('view-board').classList.contains('active')) renderBoard();
}, 4000);

/* ---------------- init ---------------- */
renderBoard();
