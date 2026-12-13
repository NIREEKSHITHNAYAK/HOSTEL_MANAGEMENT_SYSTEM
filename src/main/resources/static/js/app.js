const API = '/api/v1/hostel-students';
let residents = [];
let roomOptions = [];
const NAME_RE = /^[A-Za-z]+( [A-Za-z]+)*$/;
let deleteTarget = null;
const money = n => '₹' + Number(n || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const el = id => document.getElementById(id);
const modal = new bootstrap.Modal(el('deleteModal'));

function alertMsg(message, type = 'danger') { el('alertArea').innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">${escapeHtml(message)}<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`; }

// Display IDs are serial positions (1, 2, 3...) over the full list ordered by the database key;
// the real database key stays on each row for edit/delete, so renumbering never mixes up records.
function serialOf(id) { return residents.findIndex(s => s.studentID === id) + 1; }

function escapeHtml(s) { return String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c])); }

function updatePreview() { let total = Number(el('totalFees').value || 0),
        paid = Number(el('feesPaid').value || 0);
    el('pendingPreview').textContent = money(Math.max(total - paid, 0)); }

function resetForm() { el('studentForm').reset();
    el('studentID').value = '';
    el('formHeading').textContent = 'Add Resident';
    el('saveBtn').innerHTML = '<i class="bi bi-check2-circle me-1"></i> Save Resident';
    el('pendingPreview').textContent = '₹0.00';
    el('studentName').classList.remove('is-invalid');
    ['totalFees', 'feesPaid'].forEach(id => el(id).classList.remove('is-invalid'));
    setEditing(false); }
async function request(url, opts = {}) { const res = await fetch(url, opts); if (!res.ok) { let data = {}; try { data = await res.json() } catch {} throw new Error(data.message || `Request failed (${res.status})`); } if (res.status === 204) return null; return res.json(); }
async function loadRooms(keep) { try { roomOptions = await request(`${API}/rooms`); } catch (e) { roomOptions = []; }
    const sel = el('roomNumber'),
        cur = keep === undefined ? sel.value : keep;
    const list = cur && !roomOptions.includes(cur) ? [...roomOptions, cur].sort() : roomOptions;
    sel.innerHTML = '<option value="">Select room</option>' + list.map(r => `<option value="${escapeHtml(r)}">${escapeHtml(r)}</option>`).join('');
    sel.value = cur || '';
    const rep = el('reportRoom'),
        rcur = rep.value;
    rep.innerHTML = '<option value="">Select room</option>' + roomOptions.map(r => `<option value="${escapeHtml(r)}">${escapeHtml(r)}</option>`).join('');
    rep.value = roomOptions.includes(rcur) ? rcur : ''; }
async function loadResidents() { try { residents = (await request(API)).sort((a, b) => a.studentID - b.studentID);
        await loadRooms();
        render();
        refreshStats();
        populateRooms(); } catch (e) { el('studentTable').innerHTML = `<tr><td colspan="7" class="empty-state"><i class="bi bi-cloud-slash"></i>Could not load database records.<br><small>${escapeHtml(e.message)}. Check MySQL and the Spring Boot server.</small></td></tr>`;
        alertMsg(e.message); } }

function render() { const q = el('searchInput').value.toLowerCase(),
        room = el('roomQuickFilter').value; const filtered = residents.filter(s => (`${serialOf(s.studentID)} ${s.studentName} ${s.roomNumber}`.toLowerCase().includes(q)) && (!room || s.roomNumber === room));
    el('recordCount').textContent = `Showing ${filtered.length} of ${residents.length} residents`; if (!filtered.length) { el('studentTable').innerHTML = '<tr><td colspan="7"><div class="empty-state"><i class="bi bi-person-lines-fill"></i>No matching residents found.</div></td></tr>'; return; }
    el('studentTable').innerHTML = filtered.map(s => `<tr><td class="resident-sub">#${serialOf(s.studentID)}</td><td><div class="resident-name">${escapeHtml(s.studentName)}</div><div class="resident-sub">Hostel resident</div></td><td><span class="badge text-bg-light border">${escapeHtml(s.roomNumber)}</span></td><td>${escapeHtml(s.admissionDate)}</td><td><div>${money(s.totalFees)}</div><div class="resident-sub">Paid: ${money(s.feesPaid)}</div></td><td><span class="pending-badge ${Number(s.pendingFees) > 0 ? 'due' : 'clear'}">${money(s.pendingFees)}</span></td><td><button class="action-btn" title="Edit" data-edit="${s.studentID}"><i class="bi bi-pencil"></i></button><button class="action-btn delete" title="Delete" data-delete="${s.studentID}"><i class="bi bi-trash3"></i></button></td></tr>`).join(''); }

function refreshStats() { let totalPaid = residents.reduce((a, s) => a + Number(s.feesPaid || 0), 0),
        due = residents.reduce((a, s) => a + Number(s.pendingFees || 0), 0),
        def = residents.filter(s => Number(s.pendingFees) > 0).length;
    el('totalResidents').textContent = residents.length;
    el('defaulters').textContent = def;
    el('collected').textContent = money(totalPaid);
    el('outstanding').textContent = money(due); }

function populateRooms() { let rooms = [...new Set(residents.map(s => s.roomNumber))].sort(); const sel = el('roomQuickFilter'),
        prev = sel.value;
    sel.innerHTML = '<option value="">All rooms</option>' + rooms.map(r => `<option value="${escapeHtml(r)}">${escapeHtml(r)}</option>`).join('');
    sel.value = rooms.includes(prev) ? prev : ''; }
function setEditing(on) { el('studentForm').closest('.panel').classList.toggle('border-primary', on); }
async function editResident(id) { const s = residents.find(x => x.studentID === id); if (!s) { alertMsg('Resident not found. Refresh and try again.'); return; }
    el('studentID').value = s.studentID;
    el('studentName').value = s.studentName;
    await loadRooms(s.roomNumber);
    el('roomNumber').value = s.roomNumber;
    el('admissionDate').value = s.admissionDate;
    el('totalFees').value = s.totalFees;
    el('feesPaid').value = s.feesPaid;
    el('studentName').classList.remove('is-invalid');
    checkFees();
    el('formHeading').textContent = 'Edit Resident';
    el('saveBtn').innerHTML = '<i class="bi bi-save me-1"></i> Update Resident';
    setEditing(true);
    updatePreview();
    el('studentForm').closest('.panel').scrollIntoView({ behavior: 'smooth', block: 'start' });
    el('studentName').focus({ preventScroll: true }); }
function askDelete(id) { deleteTarget = id;
    modal.show(); }
el('studentTable').addEventListener('click', e => { const b = e.target.closest('button[data-edit],button[data-delete]'); if (!b) return; if (b.dataset.edit) editResident(Number(b.dataset.edit)); else askDelete(Number(b.dataset.delete)); });
function checkFees() { const tv = el('totalFees').value,
        pv = el('feesPaid').value,
        t = Number(tv),
        p = Number(pv); let tm = '',
        pm = ''; if (tv !== '' && (isNaN(t) || t < 0)) tm = 'Total fees cannot be negative.'; if (pv !== '' && (isNaN(p) || p < 0)) pm = 'Fees paid cannot be negative.'; else if (!tm && tv !== '' && pv !== '' && p > t) pm = 'Fees paid cannot exceed total fees.';
    el('totalError').textContent = tm;
    el('paidError').textContent = pm;
    el('totalFees').classList.toggle('is-invalid', !!tm);
    el('feesPaid').classList.toggle('is-invalid', !!pm); return !tm && !pm; }
['totalFees', 'feesPaid'].forEach(id => el(id).addEventListener('input', checkFees));
function checkName() { const v = el('studentName').value.trim(),
        bad = v !== '' && !NAME_RE.test(v);
    el('studentName').classList.toggle('is-invalid', bad); return !bad; }
el('studentName').addEventListener('input', e => { const i = e.target, c = i.selectionStart, old = i.value, v = old.replace(/[^A-Za-z ]/g, ''); if (v !== old) { i.value = v; const p = Math.max(0, (c || 0) - (old.length - v.length)); i.setSelectionRange(p, p); } checkName(); });
el('studentForm').addEventListener('submit', async e => { e.preventDefault(); let total = Number(el('totalFees').value),
        paid = Number(el('feesPaid').value); if (!checkFees()) { alertMsg(el('paidError').textContent || el('totalError').textContent); el((el('paidError').textContent ? 'feesPaid' : 'totalFees')).focus(); return; } if (!el('studentName').value.trim() || !checkName()) { alertMsg('Student name may contain only English letters (A-Z, a-z), with single spaces between words.'); el('studentName').focus(); return; } if (!el('roomNumber').value) { alertMsg('Select a room number from the list.'); return; } const id = el('studentID').value; const data = { studentName: el('studentName').value.trim(), roomNumber: el('roomNumber').value.trim().toUpperCase(), admissionDate: el('admissionDate').value, totalFees: total, feesPaid: paid }; try { await request(id ? `${API}/${id}` : API, { method: id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
        alertMsg(id ? 'Resident updated successfully.' : 'Resident added successfully.', 'success');
        resetForm();
        await loadResidents(); } catch (err) { alertMsg(err.message); } });
el('confirmDelete').addEventListener('click', async() => { if (deleteTarget == null) return; try { await request(`${API}/${deleteTarget}`, { method: 'DELETE' });
        modal.hide();
        alertMsg('Resident record deleted.', 'success');
        await loadResidents(); } catch (e) { alertMsg(e.message); }
    deleteTarget = null; });
['totalFees', 'feesPaid'].forEach(id => el(id).addEventListener('input', updatePreview));
el('resetBtn').addEventListener('click', resetForm);
el('refreshBtn').addEventListener('click', loadResidents);
el('searchInput').addEventListener('input', render);
el('roomQuickFilter').addEventListener('change', render);

function renderReport(title, rows) { if (!rows.length) { el('reportResult').innerHTML = `<div class="report-title">${escapeHtml(title)}</div><div class="empty-state">No records found for this report.</div>`; return; }
    el('reportResult').innerHTML = `<div class="report-title">${escapeHtml(title)} <span class="badge text-bg-light">${rows.length}</span></div><div class="table-responsive"><table class="table table-sm report-table"><thead><tr><th>ID</th><th>Student</th><th>Room</th><th>Admission</th><th>Pending</th></tr></thead><tbody>${rows.map(s => `<tr><td>${serialOf(s.studentID) || '-'}</td><td>${escapeHtml(s.studentName)}</td><td>${escapeHtml(s.roomNumber)}</td><td>${escapeHtml(s.admissionDate)}</td><td>${money(s.pendingFees)}</td></tr>`).join('')}</tbody></table></div>`; }
el('pendingReportBtn').addEventListener('click', async () => { try { let data = await request(`${API}/reports/pending-fees`); renderReport('Pending Fees / Defaulters', data); } catch (e) { alertMsg(e.message); } });
el('roomReportBtn').addEventListener('click', async () => { let room = el('reportRoom').value.trim(); if (!room) { alertMsg('Select a room to run the report.', 'warning'); return; } try { let data = await request(`${API}/reports/room?${new URLSearchParams({ roomNo: room })}`); renderReport(`Room Report — ${room}`, data); } catch (e) { alertMsg(e.message); } });
el('admissionsReportBtn').addEventListener('click', async () => { let start = el('dateStart').value, end = el('dateEnd').value; if (!start || !end) { alertMsg('Select both start and end dates.', 'warning'); return; } try { let data = await request(`${API}/reports/admissions?${new URLSearchParams({ start, end })}`); renderReport(`Admissions — ${start} to ${end}`, data); } catch (e) { alertMsg(e.message); } });
el('todayLabel').textContent = new Date().toLocaleDateString('en-IN', { weekday: 'short', day: '2-digit', month: 'short', year: 'numeric' }); el('admissionDate').max = new Date().toISOString().slice(0, 10); loadResidents();