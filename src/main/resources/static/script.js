// Configuration
const API_BASE_URL = 'http://localhost:8081';
let authToken = null;
let currentOfficer = null;

// State for filtering
let allOfficers = [];
let allVehicles = [];
let allViolations = [];
let allCrimes = [];

// Initialize
document.addEventListener('DOMContentLoaded', function() {
    const savedToken = localStorage.getItem('authToken');
    const savedOfficer = localStorage.getItem('currentOfficer');
    
    if (savedToken && savedOfficer) {
        authToken = savedToken;
        currentOfficer = JSON.parse(savedOfficer);
        showDashboard();
    } else {
        showAuthSection();
    }
});

// Navigation Functions
function navigateTo(page) {
    event.preventDefault();
    
    const titles = {
        dashboard: 'Dashboard',
        officers: 'Officers Management',
        vehicles: 'Vehicles Management',
        violations: 'Violations Management',
        crimes: 'Crimes Management',
        reports: 'Reports & Analytics'
    };
    
    document.getElementById('pageTitle').textContent = titles[page] || 'Dashboard';
    
    document.querySelectorAll('.page-container').forEach(p => {
        p.style.display = 'none';
    });
    
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });
    
    const navItem = document.getElementById('nav-' + page);
    if (navItem) navItem.classList.add('active');
    
    const pageEl = document.getElementById(page + 'Page');
    if (pageEl) {
        pageEl.style.display = 'block';
        
        if (page === 'dashboard') loadDashboardData();
        else if (page === 'officers') loadOfficers();
        else if (page === 'vehicles') loadVehicles();
        else if (page === 'violations') loadViolations();
        else if (page === 'crimes') loadCrimes();
        else if (page === 'reports') loadReports();
    }
}

function showAuthSection() {
    document.querySelector('.sidebar').style.display = 'none';
    document.querySelector('.main-content').style.marginLeft = '0';
    document.getElementById('authSection').style.display = 'block';
    document.querySelectorAll('.page-container').forEach(p => {
        p.style.display = 'none';
    });
}

function showDashboard() {
    document.querySelector('.sidebar').style.display = 'block';
    document.querySelector('.main-content').style.marginLeft = '260px';
    document.getElementById('authSection').style.display = 'none';
    document.getElementById('userBadge').textContent = currentOfficer.badgeNumber || 'Officer';
    navigateTo('dashboard');
}

// Authentication Functions
function switchTab(tabName) {
    event.preventDefault();
    
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    document.getElementById(tabName + 'Tab').classList.add('active');
    event.target.classList.add('active');

    document.getElementById('loginError').innerHTML = '';
    document.getElementById('registerError').innerHTML = '';
    document.getElementById('registerSuccess').innerHTML = '';
}

async function handleLogin(event) {
    event.preventDefault();
    
    const badge = document.getElementById('loginBadge').value;
    const password = document.getElementById('loginPassword').value;
    const errorDiv = document.getElementById('loginError');
    
    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                badgeNumber: badge,
                password: password
            })
        });

        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            currentOfficer = {
                id: data.id,
                badgeNumber: data.badgeNumber,
                username: data.username
            };
            
            localStorage.setItem('authToken', authToken);
            localStorage.setItem('currentOfficer', JSON.stringify(currentOfficer));
            
            document.getElementById('loginBadge').value = '';
            document.getElementById('loginPassword').value = '';
            errorDiv.innerHTML = '';
            
            showDashboard();
        } else {
            const error = await response.json();
            errorDiv.innerHTML = error.message || 'Invalid credentials';
            errorDiv.classList.add('show');
        }
    } catch (error) {
        errorDiv.innerHTML = 'Error: ' + error.message;
        errorDiv.classList.add('show');
    }
}

async function handleRegister(event) {
    event.preventDefault();
    
    const badge = document.getElementById('regBadge').value;
    const name = document.getElementById('regName').value;
    const rank = document.getElementById('regRank').value;
    const role = document.getElementById('regRole').value;
    const password = document.getElementById('regPassword').value;
    const errorDiv = document.getElementById('registerError');
    const successDiv = document.getElementById('registerSuccess');
    
    try {
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                badgeNumber: badge,
                username: name,
                rank: rank,
                roles: [role],
                password: password
            })
        });

        if (response.ok) {
            successDiv.innerHTML = 'Officer registered successfully! You can now login.';
            successDiv.classList.add('show');
            errorDiv.innerHTML = '';
            
            document.getElementById('regBadge').value = '';
            document.getElementById('regName').value = '';
            document.getElementById('regRank').value = '';
            document.getElementById('regRole').value = '';
            document.getElementById('regPassword').value = '';
            
            setTimeout(() => {
                switchTab('login');
            }, 2000);
        } else {
            const error = await response.json();
            errorDiv.innerHTML = error.message || 'Registration failed';
            errorDiv.classList.add('show');
            successDiv.innerHTML = '';
        }
    } catch (error) {
        errorDiv.innerHTML = 'Error: ' + error.message;
        errorDiv.classList.add('show');
    }
}

function handleLogout() {
    authToken = null;
    currentOfficer = null;
    localStorage.removeItem('authToken');
    localStorage.removeItem('currentOfficer');
    showAuthSection();
}

// Helper Function
async function fetchWithAuth(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    
    if (authToken) {
        headers['Authorization'] = `Bearer ${authToken}`;
    }
    
    const response = await fetch(url, {
        ...options,
        headers
    });
    
    if (response.status === 401) {
        handleLogout();
        return null;
    }
    
    return response;
}

// Dashboard Functions
async function loadDashboardData() {
    try {
        const [officersRes, vehiclesRes, violationsRes, crimesRes] = await Promise.all([
            fetchWithAuth(`${API_BASE_URL}/officers`),
            fetchWithAuth(`${API_BASE_URL}/vehicles`),
            fetchWithAuth(`${API_BASE_URL}/violations`),
            fetchWithAuth(`${API_BASE_URL}/crimes`)
        ]);
        
        if (officersRes?.ok) {
            const officers = await officersRes.json();
            document.getElementById('totalOfficers').textContent = officers.length;
        }
        
        if (vehiclesRes?.ok) {
            const vehicles = await vehiclesRes.json();
            document.getElementById('totalVehicles').textContent = vehicles.length;
        }
        
        if (violationsRes?.ok) {
            const violations = await violationsRes.json();
            document.getElementById('totalViolations').textContent = violations.length;
            displayRecentViolations(violations.slice(0, 5));
        }
        
        if (crimesRes?.ok) {
            const crimes = await crimesRes.json();
            document.getElementById('totalCrimes').textContent = crimes.length;
            displayRecentCrimes(crimes.slice(0, 5));
        }
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
}

function displayRecentViolations(violations) {
    const container = document.getElementById('recentViolations');
    if (violations.length === 0) {
        container.innerHTML = '<p class="empty-state">No violations recorded</p>';
        return;
    }
    
    let html = '<table><thead><tr><th>Type</th><th>Date</th><th>Fine</th></tr></thead><tbody>';
    violations.forEach(v => {
        html += `<tr><td>${v.violationType || 'N/A'}</td><td>${v.violationDate || 'N/A'}</td><td>$${v.fineAmount || '0'}</td></tr>`;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

function displayRecentCrimes(crimes) {
    const container = document.getElementById('recentCrimes');
    if (crimes.length === 0) {
        container.innerHTML = '<p class="empty-state">No crimes recorded</p>';
        return;
    }
    
    let html = '<table><thead><tr><th>Type</th><th>Date</th><th>Status</th></tr></thead><tbody>';
    crimes.forEach(c => {
        html += `<tr><td>${c.crimeType || 'N/A'}</td><td>${c.crimeDate || 'N/A'}</td><td>${c.status || 'N/A'}</td></tr>`;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

// Officers Functions
async function loadOfficers() {
    const loading = document.getElementById('officersLoading');
    const table = document.getElementById('officersTable');
    const tbody = document.getElementById('officersBody');
    const error = document.getElementById('officersError');
    
    loading.style.display = 'block';
    table.style.display = 'none';
    error.innerHTML = '';
    
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/officers`);
        if (response?.ok) {
            allOfficers = await response.json();
            tbody.innerHTML = '';
            
            allOfficers.forEach(officer => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${officer.id || 'N/A'}</td>
                    <td>${officer.badgeNumber || 'N/A'}</td>
                    <td>${officer.username || 'N/A'}</td>
                    <td>${officer.rank || 'N/A'}</td>
                    <td>${officer.roles?.join(', ') || 'N/A'}</td>
                    <td>
                        <button class="action-btn edit">Edit</button>
                        <button class="action-btn delete">Delete</button>
                    </td>
                `;
                tbody.appendChild(row);
            });
            
            loading.style.display = 'none';
            table.style.display = 'table';
        }
    } catch (error) {
        error.innerHTML = 'Error loading officers: ' + error.message;
        error.classList.add('show');
        loading.style.display = 'none';
    }
}

function filterOfficers() {
    const searchTerm = document.getElementById('officerSearch').value.toLowerCase();
    const tbody = document.getElementById('officersBody');
    
    tbody.innerHTML = '';
    
    allOfficers.filter(officer => {
        const badge = officer.badgeNumber || '';
        const name = officer.username || '';
        return badge.toLowerCase().includes(searchTerm) || name.toLowerCase().includes(searchTerm);
    }).forEach(officer => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${officer.id}</td>
            <td>${officer.badgeNumber}</td>
            <td>${officer.username}</td>
            <td>${officer.rank}</td>
            <td>${officer.roles?.join(', ')}</td>
            <td>
                <button class="action-btn edit">Edit</button>
                <button class="action-btn delete">Delete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function openAddOfficerModal() {
    document.getElementById('officerModal').classList.add('show');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

async function handleAddOfficer(event) {
    event.preventDefault();
    
    const badge = document.getElementById('officerBadge').value;
    const name = document.getElementById('officerName').value;
    const rank = document.getElementById('officerRank').value;
    const role = document.getElementById('officerRole').value;
    const password = document.getElementById('officerPassword').value;
    
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            body: JSON.stringify({
                badgeNumber: badge,
                username: name,
                rank: rank,
                roles: [role],
                password: password
            })
        });
        
        if (response?.ok) {
            closeModal('officerModal');
            document.querySelector('#officerModal form').reset();
            loadOfficers();
        }
    } catch (error) {
        console.error('Error adding officer:', error);
    }
}

// Vehicles Functions
async function loadVehicles() {
    const loading = document.getElementById('vehiclesLoading');
    const table = document.getElementById('vehiclesTable');
    const tbody = document.getElementById('vehiclesBody');
    const error = document.getElementById('vehiclesError');
    
    loading.style.display = 'block';
    table.style.display = 'none';
    error.innerHTML = '';
    
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/vehicles`);
        if (response?.ok) {
            allVehicles = await response.json();
            tbody.innerHTML = '';
            
            allVehicles.forEach(vehicle => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${vehicle.id}</td>
                    <td>${vehicle.licensePlate}</td>
                    <td>${vehicle.make}</td>
                    <td>${vehicle.model}</td>
                    <td>${vehicle.year}</td>
                    <td>${vehicle.owner}</td>
                    <td>
                        <button class="action-btn edit">Edit</button>
                        <button class="action-btn delete">Delete</button>
                    </td>
                `;
                tbody.appendChild(row);
            });
            
            loading.style.display = 'none';
            table.style.display = 'table';
        }
    } catch (error) {
        error.innerHTML = 'Error: ' + error.message;
        error.classList.add('show');
        loading.style.display = 'none';
    }
}

function filterVehicles() {
    const searchTerm = document.getElementById('vehicleSearch').value.toLowerCase();
    const tbody = document.getElementById('vehiclesBody');
    tbody.innerHTML = '';
    
    allVehicles.filter(v => (v.licensePlate || '').toLowerCase().includes(searchTerm)).forEach(vehicle => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${vehicle.id}</td>
            <td>${vehicle.licensePlate}</td>
            <td>${vehicle.make}</td>
            <td>${vehicle.model}</td>
            <td>${vehicle.year}</td>
            <td>${vehicle.owner}</td>
            <td>
                <button class="action-btn edit">Edit</button>
                <button class="action-btn delete">Delete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function openAddVehicleModal() {
    document.getElementById('vehicleModal').classList.add('show');
}

async function handleAddVehicle(event) {
    event.preventDefault();
    closeModal('vehicleModal');
    document.querySelector('#vehicleModal form').reset();
    loadVehicles();
}

// Violations Functions
async function loadViolations() {
    const loading = document.getElementById('violationsLoading');
    const table = document.getElementById('violationsTable');
    const tbody = document.getElementById('violationsBody');
    const error = document.getElementById('violationsError');
    
    loading.style.display = 'block';
    table.style.display = 'none';
    error.innerHTML = '';
    
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/violations`);
        if (response?.ok) {
            allViolations = await response.json();
            tbody.innerHTML = '';
            
            allViolations.forEach(violation => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${violation.id}</td>
                    <td>${violation.vehicle || 'N/A'}</td>
                    <td>${violation.violationType || 'N/A'}</td>
                    <td>${violation.violationDate || 'N/A'}</td>
                    <td>${violation.location || 'N/A'}</td>
                    <td>${violation.officer || 'N/A'}</td>
                    <td>$${violation.fineAmount || '0'}</td>
                    <td>
                        <button class="action-btn edit">Edit</button>
                        <button class="action-btn delete">Delete</button>
                    </td>
                `;
                tbody.appendChild(row);
            });
            
            loading.style.display = 'none';
            table.style.display = 'table';
        }
    } catch (error) {
        error.innerHTML = 'Error: ' + error.message;
        error.classList.add('show');
        loading.style.display = 'none';
    }
}

function filterViolations() {
    const searchTerm = document.getElementById('violationSearch').value.toLowerCase();
    const tbody = document.getElementById('violationsBody');
    tbody.innerHTML = '';
    
    allViolations.filter(v => {
        const type = v.violationType || '';
        const loc = v.location || '';
        return type.toLowerCase().includes(searchTerm) || loc.toLowerCase().includes(searchTerm);
    }).forEach(violation => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${violation.id}</td>
            <td>${violation.vehicle || 'N/A'}</td>
            <td>${violation.violationType || 'N/A'}</td>
            <td>${violation.violationDate || 'N/A'}</td>
            <td>${violation.location || 'N/A'}</td>
            <td>${violation.officer || 'N/A'}</td>
            <td>$${violation.fineAmount || '0'}</td>
            <td>
                <button class="action-btn edit">Edit</button>
                <button class="action-btn delete">Delete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function openAddViolationModal() {
    document.getElementById('violationModal').classList.add('show');
}

async function handleAddViolation(event) {
    event.preventDefault();
    closeModal('violationModal');
    document.querySelector('#violationModal form').reset();
    loadViolations();
}

// Crimes Functions
async function loadCrimes() {
    const loading = document.getElementById('crimesLoading');
    const table = document.getElementById('crimesTable');
    const tbody = document.getElementById('crimesBody');
    const error = document.getElementById('crimesError');
    
    loading.style.display = 'block';
    table.style.display = 'none';
    error.innerHTML = '';
    
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/crimes`);
        if (response?.ok) {
            allCrimes = await response.json();
            tbody.innerHTML = '';
            
            allCrimes.forEach(crime => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${crime.id}</td>
                    <td>${crime.crimeType || 'N/A'}</td>
                    <td>${crime.crimeDate || 'N/A'}</td>
                    <td>${crime.location || 'N/A'}</td>
                    <td>${crime.suspect || 'N/A'}</td>
                    <td><span style="background: ${getStatusColor(crime.status)}; padding: 5px 10px; border-radius: 5px; color: white;">${crime.status || 'N/A'}</span></td>
                    <td>
                        <button class="action-btn edit">Edit</button>
                        <button class="action-btn delete">Delete</button>
                    </td>
                `;
                tbody.appendChild(row);
            });
            
            loading.style.display = 'none';
            table.style.display = 'table';
        }
    } catch (error) {
        error.innerHTML = 'Error: ' + error.message;
        error.classList.add('show');
        loading.style.display = 'none';
    }
}

function filterCrimes() {
    const statusFilter = document.getElementById('crimeFilter').value;
    const tbody = document.getElementById('crimesBody');
    tbody.innerHTML = '';
    
    allCrimes.filter(c => statusFilter === '' || c.status === statusFilter).forEach(crime => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${crime.id}</td>
            <td>${crime.crimeType || 'N/A'}</td>
            <td>${crime.crimeDate || 'N/A'}</td>
            <td>${crime.location || 'N/A'}</td>
            <td>${crime.suspect || 'N/A'}</td>
            <td><span style="background: ${getStatusColor(crime.status)}; padding: 5px 10px; border-radius: 5px; color: white;">${crime.status || 'N/A'}</span></td>
            <td>
                <button class="action-btn edit">Edit</button>
                <button class="action-btn delete">Delete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function getStatusColor(status) {
    const colors = {
        'PENDING': '#f39c12',
        'INVESTIGATING': '#3498db',
        'RESOLVED': '#27ae60'
    };
    return colors[status] || '#95a5a6';
}

function openAddCrimeModal() {
    document.getElementById('crimeModal').classList.add('show');
}

async function handleAddCrime(event) {
    event.preventDefault();
    closeModal('crimeModal');
    document.querySelector('#crimeModal form').reset();
    loadCrimes();
}

// Reports Functions
async function loadReports() {
    const summary = document.getElementById('reportsSummary');
    
    try {
        const [officersRes, vehiclesRes, violationsRes, crimesRes] = await Promise.all([
            fetchWithAuth(`${API_BASE_URL}/officers`),
            fetchWithAuth(`${API_BASE_URL}/vehicles`),
            fetchWithAuth(`${API_BASE_URL}/violations`),
            fetchWithAuth(`${API_BASE_URL}/crimes`)
        ]);
        
        let totalFines = 0, pendingCrimes = 0;
        let officersCount = 0, vehiclesCount = 0, violationsCount = 0, crimesCount = 0;
        
        if (violationsRes?.ok) {
            const violations = await violationsRes.json();
            violationsCount = violations.length;
            totalFines = violations.reduce((sum, v) => sum + (v.fineAmount || 0), 0);
        }
        
        if (crimesRes?.ok) {
            const crimes = await crimesRes.json();
            crimesCount = crimes.length;
            pendingCrimes = crimes.filter(c => c.status === 'PENDING').length;
        }
        
        if (officersRes?.ok) officersCount = (await officersRes.json()).length;
        if (vehiclesRes?.ok) vehiclesCount = (await vehiclesRes.json()).length;
        
        summary.innerHTML = `
            <div class="stat-item"><h4>Total Officers</h4><div class="value">${officersCount}</div></div>
            <div class="stat-item"><h4>Total Vehicles</h4><div class="value">${vehiclesCount}</div></div>
            <div class="stat-item"><h4>Total Violations</h4><div class="value">${violationsCount}</div></div>
            <div class="stat-item"><h4>Total Crimes</h4><div class="value">${crimesCount}</div></div>
            <div class="stat-item"><h4>Total Fines Collected</h4><div class="value">$${totalFines}</div></div>
            <div class="stat-item"><h4>Pending Cases</h4><div class="value">${pendingCrimes}</div></div>
        `;
        
        document.getElementById('violationStats').innerHTML = '<p style="text-align: center; color: #7f8c8d;">Violations trend coming soon</p>';
        document.getElementById('crimeStats').innerHTML = '<p style="text-align: center; color: #7f8c8d;">Crimes distribution coming soon</p>';
    } catch (error) {
        console.error('Error loading reports:', error);
    }
}
