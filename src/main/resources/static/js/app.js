const API = '/api/v1/employees';
let employees = [];
let deleteTargetId = null;

const employeeModal = new bootstrap.Modal(document.getElementById('employeeModal'));
const deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
const toast = new bootstrap.Toast(document.getElementById('appToast'), { delay: 3200 });

const $ = (id) => document.getElementById(id);
const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(Number(value || 0));
const escapeHtml = (value) => String(value ?? '').replace(/[&<>"']/g, ch => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
const initials = (name) => String(name || '?').trim().split(/\s+/).slice(0,2).map(part => part[0]).join('').toUpperCase();

function showToast(message, isError = false) {
  $('toastMessage').textContent = message;
  $('appToast').style.background = isError ? '#9f3038' : '#20283a';
  toast.show();
}

async function request(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(options.headers || {}) }
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const data = await response.json();
      message = data.message || data.error || message;
    } catch (_) { /* response may have no JSON body */ }
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}

async function loadEmployees() {
  $('employeeTableBody').innerHTML = '<tr><td colspan="6" class="loading-cell"><span class="spinner-border spinner-border-sm me-2"></span>Loading employee records...</td></tr>';
  try {
    employees = await request(API);
    renderEmployees();
    updateStats();
  } catch (error) {
    $('employeeTableBody').innerHTML = `<tr><td colspan="6" class="empty-cell">Unable to load records: ${escapeHtml(error.message)}. Check that the backend and MySQL are running.</td></tr>`;
    $('recordCount').textContent = 'Could not load records';
    showToast(error.message, true);
  }
}

function renderEmployees() {
  const query = $('searchInput').value.trim().toLowerCase();
  const gender = $('genderFilter').value;
  const filtered = employees.filter(emp => {
    const matchesText = String(emp.empName).toLowerCase().includes(query) || String(emp.empno).includes(query);
    return matchesText && (!gender || emp.gender === gender);
  });
  if (!filtered.length) {
    $('employeeTableBody').innerHTML = `<tr><td colspan="6" class="empty-cell"><i class="bi bi-inbox fs-4 d-block mb-2"></i>${employees.length ? 'No employees match your search.' : 'No employee records yet. Add your first employee to get started.'}</td></tr>`;
  } else {
    $('employeeTableBody').innerHTML = filtered.map(emp => `
      <tr>
        <td><div class="employee-cell"><div class="employee-avatar">${escapeHtml(initials(emp.empName))}</div><div><div class="employee-name">${escapeHtml(emp.empName)}</div><div class="employee-sub">Employee record</div></div></div></td>
        <td><span class="id-chip">EMP-${String(emp.empno).padStart(4,'0')}</span></td>
        <td>${escapeHtml(emp.doj)}</td>
        <td><span class="gender-chip ${emp.gender === 'Female' ? 'female' : emp.gender === 'Other' ? 'other' : ''}">${escapeHtml(emp.gender)}</span></td>
        <td class="salary-cell">${money(emp.bsalary)}</td>
        <td class="text-end"><button class="action-btn" title="Edit employee" data-action="edit" data-id="${emp.empno}"><i class="bi bi-pencil"></i></button><button class="action-btn delete" title="Delete employee" data-action="delete" data-id="${emp.empno}"><i class="bi bi-trash3"></i></button></td>
      </tr>`).join('');
  }
  $('recordCount').textContent = `Showing ${filtered.length} of ${employees.length} employee${employees.length === 1 ? '' : 's'}`;
}

function updateStats() {
  const count = employees.length;
  const male = employees.filter(e => e.gender === 'Male').length;
  const female = employees.filter(e => e.gender === 'Female').length;
  const avg = count ? employees.reduce((sum, e) => sum + Number(e.bsalary), 0) / count : 0;
  $('totalCount').textContent = count;
  $('maleCount').textContent = male;
  $('femaleCount').textContent = female;
  $('averageSalary').textContent = money(avg);
}

function openCreateModal() {
  $('employeeForm').reset();
  $('employeeForm').classList.remove('was-validated');
  $('empno').value = '';
  $('salaryError').textContent = '';
  $('employeeModalTitle').textContent = 'Add employee';
  $('saveEmployeeBtn').innerHTML = '<i class="bi bi-check2 me-1"></i>Save employee';
  $('doj').max = new Date().toISOString().slice(0,10);
  employeeModal.show();
}

function openEditModal(emp) {
  $('employeeForm').reset();
  $('employeeForm').classList.remove('was-validated');
  $('salaryError').textContent = '';
  $('empno').value = emp.empno;
  $('empName').value = emp.empName;
  $('doj').value = emp.doj;
  $('doj').max = new Date().toISOString().slice(0,10);
  $('gender').value = emp.gender;
  $('bsalary').value = emp.bsalary;
  $('employeeModalTitle').textContent = 'Edit employee';
  $('saveEmployeeBtn').innerHTML = '<i class="bi bi-check2 me-1"></i>Update employee';
  employeeModal.show();
}

function validateEmployeeForm() {
  const form = $('employeeForm');
  form.classList.add('was-validated');
  $('salaryError').textContent = '';
  const salary = Number($('bsalary').value);
  const date = $('doj').value;
  const today = new Date().toISOString().slice(0,10);
  const name = $('empName').value.trim();
  const validName = /^[\p{L}][\p{L}\p{M} .'-]*$/u.test(name);
  $('empName').setCustomValidity(validName ? '' : 'Employee name must contain letters only. Numbers and special characters are not allowed.');
  if (!validName) $('empName').reportValidity();
  if (!Number.isFinite(salary) || salary <= 0) $('salaryError').textContent = 'Salary must be greater than zero.';
  if (date && date > today) $('doj').setCustomValidity('Date cannot be in the future.');
  else $('doj').setCustomValidity('');
  return form.checkValidity() && salary > 0;
}

async function saveEmployee(event) {
  event.preventDefault();
  if (!validateEmployeeForm()) return;
  const id = $('empno').value;
  const payload = {
    empName: $('empName').value.trim(),
    doj: $('doj').value,
    gender: $('gender').value,
    bsalary: Number($('bsalary').value).toFixed(2)
  };
  const button = $('saveEmployeeBtn');
  button.disabled = true;
  try {
    await request(id ? `${API}/${id}` : API, { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    employeeModal.hide();
    showToast(id ? 'Employee updated successfully.' : 'Employee added successfully.');
    await loadEmployees();
  } catch (error) {
    showToast(error.message, true);
  } finally {
    button.disabled = false;
  }
}

function showDeleteDialog(id) {
  const emp = employees.find(e => e.empno === id);
  if (!emp) return;
  deleteTargetId = id;
  $('deleteMessage').textContent = `The record for ${emp.empName} (EMP-${String(id).padStart(4,'0')}) will be permanently deleted.`;
  deleteModal.show();
}

async function deleteEmployee() {
  if (deleteTargetId == null) return;
  $('confirmDeleteBtn').disabled = true;
  try {
    await request(`${API}/${deleteTargetId}`, { method: 'DELETE' });
    deleteModal.hide();
    showToast('Employee deleted successfully.');
    deleteTargetId = null;
    await loadEmployees();
  } catch (error) {
    showToast(error.message, true);
  } finally {
    $('confirmDeleteBtn').disabled = false;
  }
}

function renderReport(title, rows) {
  $('reportTitle').textContent = title;
  $('reportSummary').innerHTML = `<strong>${rows.length}</strong> matching employee${rows.length === 1 ? '' : 's'} found
    ${rows.length ? `<div class="table-responsive"><table><thead><tr><th>ID</th><th>Name</th><th>Joining date</th><th>Gender</th><th>Basic salary</th></tr></thead><tbody>${rows.map(e => `<tr><td>EMP-${String(e.empno).padStart(4,'0')}</td><td>${escapeHtml(e.empName)}</td><td>${escapeHtml(e.doj)}</td><td>${escapeHtml(e.gender)}</td><td>${money(e.bsalary)}</td></tr>`).join('')}</tbody></table></div>` : '<p class="mb-0 mt-2">Try changing the report criteria.</p>'}`;
  $('reportResult').classList.remove('d-none');
  $('reportResult').scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

async function runReport(title, query) {
  try {
    const rows = await request(`${API}/reports/${query}`);
    renderReport(title, rows);
  } catch (error) { showToast(error.message, true); }
}

$('employeeForm').addEventListener('submit', saveEmployee);
$('addEmployeeBtn').addEventListener('click', openCreateModal);
$('addTopBtn').addEventListener('click', openCreateModal);
$('refreshBtn').addEventListener('click', loadEmployees);
$('searchInput').addEventListener('input', renderEmployees);
$('genderFilter').addEventListener('change', renderEmployees);
$('confirmDeleteBtn').addEventListener('click', deleteEmployee);
$('clearReportBtn').addEventListener('click', () => $('reportResult').classList.add('d-none'));

$('employeeTableBody').addEventListener('click', event => {
  const button = event.target.closest('button[data-action]');
  if (!button) return;
  const id = Number(button.dataset.id);
  if (button.dataset.action === 'edit') {
    const emp = employees.find(e => e.empno === id);
    if (emp) openEditModal(emp);
  } else if (button.dataset.action === 'delete') showDeleteDialog(id);
});

$('prefixForm').addEventListener('submit', event => {
  event.preventDefault();
  const letter = $('prefixLetter').value.trim();
  if (!letter) return;
  runReport(`Names starting with “${letter}”`, `prefix?letter=${encodeURIComponent(letter)}`);
});
$('experienceForm').addEventListener('submit', event => {
  event.preventDefault();
  const years = $('experienceYears').value;
  if (years === '') return;
  runReport(`At least ${years} years of service`, `experience?years=${encodeURIComponent(years)}`);
});
$('salaryForm').addEventListener('submit', event => {
  event.preventDefault();
  const salary = Number($('minSalary').value);
  if (!salary || salary <= 0) { showToast('Enter a minimum salary greater than zero.', true); return; }
  runReport(`Salary at or above ${money(salary)}`, `salary?minSalary=${encodeURIComponent(salary)}`);
});

$('menuToggle').addEventListener('click', () => $('sidebar').classList.toggle('open'));
document.querySelectorAll('.side-link').forEach(link => link.addEventListener('click', () => $('sidebar').classList.remove('open')));

loadEmployees();
